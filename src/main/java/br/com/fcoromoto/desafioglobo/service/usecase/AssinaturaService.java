package br.com.fcoromoto.desafioglobo.service.usecase;

import br.com.fcoromoto.desafioglobo.dto.AssinaturaResponse;
import br.com.fcoromoto.desafioglobo.event.CobrancaPagamentoCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.EventType;
import br.com.fcoromoto.desafioglobo.exception.AssinaturaAtivaExistenteException;
import br.com.fcoromoto.desafioglobo.exception.AssinaturaCriadaAguardandoPagamentoException;
import br.com.fcoromoto.desafioglobo.exception.PlanoInvalidoException;
import br.com.fcoromoto.desafioglobo.exception.UsuarioSemAssinaturaAtivaException;
import br.com.fcoromoto.desafioglobo.mapper.AssinaturaMapper;
import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import br.com.fcoromoto.desafioglobo.model.assinatura.AssinaturaEvento;
import br.com.fcoromoto.desafioglobo.model.assinatura.StatusAssinatura;
import br.com.fcoromoto.desafioglobo.model.assinatura.TipoEventoAssinatura;
import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import br.com.fcoromoto.desafioglobo.model.cobranca.StatusCobranca;
import br.com.fcoromoto.desafioglobo.model.pagamento.PagamentoTentativa;
import br.com.fcoromoto.desafioglobo.model.plano.PlanoCodigo;
import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLock;
import br.com.fcoromoto.desafioglobo.model.usuario.Usuario;
import br.com.fcoromoto.desafioglobo.repository.AssinaturaRepository;
import br.com.fcoromoto.desafioglobo.repository.PlanoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static br.com.fcoromoto.desafioglobo.model.pagamento.StatusPagamentoTentativa.FALHA;
import static br.com.fcoromoto.desafioglobo.model.pagamento.StatusPagamentoTentativa.SUCESSO;

@Slf4j
@Service
@RequiredArgsConstructor
public class AssinaturaService {
    private static final Integer NUMERO_MAXIMO_TENTATIVAS_PAGAMENTO = 3;

    private final AssinaturaMapper assinaturaMapper;

    private final AssinaturaRepository assinaturaRepository;
    private final PlanoRepository planoRepository;

    private final ApplicationEventPublisher applicationEventPublisher;
    private final UsuarioService usuarioService;

    @Transactional
    @CachePut(cacheNames = "assinaturaAtiva", key = "#usuarioId", unless = "#result == null")
    public AssinaturaResponse criarAssinatura(UUID usuarioId, PlanoCodigo planoCodigo) {
        // 1) Buscar Usuario
        var usuarioDTO = usuarioService.buscarPorId(usuarioId);
        var usuario = Usuario.builder().id(usuarioDTO.getId()).build();

        // 2) Validar

        // 2.1) Verificar se já possui assinatura ativa
        assinaturaRepository.findByUsuarioIdAndStatus(usuarioId, StatusAssinatura.ATIVA)
                .ifPresent(a -> {throw new AssinaturaAtivaExistenteException();});

        // 2.2) Verificar se já possui assinatura criada aguardando pagamento
        assinaturaRepository.findByUsuarioIdAndStatus(usuarioId, StatusAssinatura.AGUARDANDO_PAGAMENTO)
                .ifPresent(a -> {
                    throw new AssinaturaCriadaAguardandoPagamentoException();
                });

        // 3) Buscar Plano
        var plano = planoRepository.findByCodigo(planoCodigo)
                .orElseThrow(() -> new PlanoInvalidoException(planoCodigo.name()));

        // 4) Criar assinatura
        var hoje = LocalDate.now();
        var assinatura = Assinatura.builder()
                .usuario(usuario)
                .plano(plano)
                .dataInicio(hoje)
                .dataExpiracao(hoje.plusMonths(1))
                .status(StatusAssinatura.AGUARDANDO_PAGAMENTO)
                .falhasRenovacaoConsecutivas(0)
                .build();


        // 5) Criar evento historico
        var eventoHistorico = AssinaturaEvento.builder()
                .assinatura(assinatura)
                .tipo(TipoEventoAssinatura.CRIADA_AGUARDANDO_PAGAMENTO)
                .detalhes("{\"plano\":\"" + plano.getCodigo().name() + "\"}")
                .build();
        assinatura.addEvento(eventoHistorico);

        // 6) Criar Cobranca Pagamento
        var competencia = assinatura.getDataInicio();
        var vencimento = competencia;
        var valorCentavos = assinatura.getPlano().getValorMensalCentavos();
        var cobranca = Cobranca.builder()
                .competencia(competencia)
                .vencimentoEm(vencimento)
                .valorCentavos(valorCentavos)
                .status(StatusCobranca.PENDENTE)
                .build();
        assinatura.addCobranca(cobranca);

        // 7) Salvar assinatura
        var assinaturaSalva = assinaturaRepository.save(assinatura);

        // 8) Emitir evento
        var event = new CobrancaPagamentoCriadaEvent(
                UUID.randomUUID(),
                EventType.COBRANCA_PAGAMENTO_CRIADA.name(),
                Instant.now(),
                assinaturaSalva.getId(),
                cobranca.getId()
        );
        applicationEventPublisher.publishEvent(event);

        return assinaturaMapper.toResponse(assinaturaSalva);
    }


    @Cacheable(cacheNames = "assinaturaAtiva", key = "#usuarioId", unless = "#result == null")
    public AssinaturaResponse buscarAssinaturaAtiva(UUID usuarioId) {
        var hoje = LocalDate.now();

        var assinatura = assinaturaRepository.findTopByUsuarioIdAndStatusInOrderByDataExpiracaoDesc(
                usuarioId,
                List.of(StatusAssinatura.ATIVA, StatusAssinatura.CANCELADA)
        );

        var assinaturaResponse = assinatura
                .filter(a ->
                        a.getStatus() == StatusAssinatura.ATIVA ||
                        (a.getStatus() == StatusAssinatura.CANCELADA && (a.getDataExpiracao() == null || !a.getDataExpiracao().isBefore(hoje))))
                .map(assinaturaMapper::toResponse)
                .orElseThrow(() -> new UsuarioSemAssinaturaAtivaException(usuarioId));

        return assinaturaResponse;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Assinatura atualizarAssinaturaQuandoErroSistemaIndisponivel(UUID assinaturaId,
                                                                 UUID cobrancaId,
                                                                 LocalDateTime hoje,
                                                                 Cobranca cobranca,
                                                                 Assinatura assinatura) {

        log.info("Sistema de pagamento indisponível. assinaturaId={}, cobrancaId={}", assinaturaId, cobrancaId);

        //Salvar numero maximo de tentativas
        var pagamentoTentativa = PagamentoTentativa.builder()
                .numeroTentativa(NUMERO_MAXIMO_TENTATIVAS_PAGAMENTO)
                .status(FALHA)
                .processadaEm(hoje)
                .build();
        cobranca.addPagamentoTentativa(pagamentoTentativa);
        cobranca.setStatus(StatusCobranca.FALHOU);

        // Salvar historico de falha
        var eventoHistorico = AssinaturaEvento.builder()
                .assinatura(assinatura)
                .tipo(TipoEventoAssinatura.CANCELADA)
                .detalhes("{\"erroPagamento\":\" SISTEMA_INDISPONIVEL \"}")
                .build();
        assinatura.addEvento(eventoHistorico);

        assinatura.setStatus(StatusAssinatura.CANCELADA);
        assinatura.setCanceladaEm(hoje);

        return assinaturaRepository.save(assinatura);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Assinatura atualizarAssinaturaQuandoPagamentoAprovado(UUID assinaturaId,
                                                           UUID cobrancaId,
                                                           Assinatura assinatura,
                                                           Cobranca cobranca, LocalDateTime hoje) {
        //  Criar Renovacao e adicionar a assinatura
        var renovacaoLock = RenovacaoLock.criar(assinatura);
        assinatura.addRenovacaoLock(renovacaoLock);

        // Atualizar cobrança assinatura e evento
        var pagamentoTentativa = PagamentoTentativa.builder()
                .numeroTentativa(cobranca.getNumeroTentativasPagamento() + 1)
                .status(SUCESSO)
                .processadaEm(hoje)
                .build();
        cobranca.addPagamentoTentativa(pagamentoTentativa);
        cobranca.setStatus(StatusCobranca.PAGO);

        var eventoHistorico = AssinaturaEvento.builder()
                .assinatura(assinatura)
                .tipo(TipoEventoAssinatura.CRIADA)
                .detalhes("{\"pagamento\":\"" + SUCESSO.name() + "\"}")
                .build();
        assinatura.addEvento(eventoHistorico);

        assinatura.setStatus(StatusAssinatura.ATIVA);


        return assinaturaRepository.save(assinatura);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Assinatura atualizarAssinaturaQuandoErroPagamentoNaoAprovado(UUID assinaturaId,
                                                                       UUID cobrancaId,
                                                                       LocalDateTime hoje,
                                                                       Cobranca cobranca,
                                                                       Assinatura assinatura) {

        log.info("Sistema de pagamento retornou pagamento não aprovado. assinaturaId={}, cobrancaId={}", assinaturaId, cobrancaId);

        //Salvar numero maximo de tentativas
        var pagamentoTentativa = PagamentoTentativa.builder()
                .numeroTentativa(cobranca.getNumeroTentativasPagamento() + 1)
                .status(FALHA)
                .processadaEm(hoje)
                .build();
        cobranca.addPagamentoTentativa(pagamentoTentativa);
        cobranca.setStatus(StatusCobranca.FALHOU);

        // Salvar historico de falha
        var eventoHistorico = AssinaturaEvento.builder()
                .assinatura(assinatura)
                .tipo(TipoEventoAssinatura.SUSPENSA)
                .detalhes("{\"erroPagamento\":\" Pagamento recusado \"}")
                .build();
        assinatura.addEvento(eventoHistorico);
        assinatura.setStatus(StatusAssinatura.SUSPENSA);

        if(cobranca.getNumeroTentativasPagamento() >= NUMERO_MAXIMO_TENTATIVAS_PAGAMENTO){
            assinatura.setStatus(StatusAssinatura.CANCELADA);
            assinatura.setCanceladaEm(hoje);

            var eventoCancelamento = AssinaturaEvento.builder()
                    .assinatura(assinatura)
                    .tipo(TipoEventoAssinatura.CANCELADA)
                    .detalhes("{\"motivo\":\" Numero maximo de tentativas de pagamento atingido \"}")
                    .build();
            assinatura.addEvento(eventoCancelamento);
        }

        return assinaturaRepository.save(assinatura);
    }

    @Transactional
    @CachePut(cacheNames = "assinaturaAtiva", key = "#usuarioId", unless = "#result == null")
    public AssinaturaResponse cancelarAssinatura(UUID usuarioId, String motivo) {
        // Buscar assinatura ativa do usuário
        var assinatura = assinaturaRepository
                .findByUsuarioIdAndStatus(usuarioId, StatusAssinatura.ATIVA)
                .orElseThrow(() -> new UsuarioSemAssinaturaAtivaException(usuarioId));

        var agora = LocalDateTime.now();

        // Registrar evento de cancelamento
        var eventoCancelamento = AssinaturaEvento.builder()
                .assinatura(assinatura)
                .tipo(TipoEventoAssinatura.CANCELADA)
                .detalhes(motivo == null ? "{}" : "{\"motivo\":\"" + motivo + "\"}")
                .build();
        assinatura.addEvento(eventoCancelamento);

        // Atualizar status e data de cancelamento
        assinatura.setStatus(StatusAssinatura.CANCELADA);
        assinatura.setCanceladaEm(agora);

        var assinaturaSalva = assinaturaRepository.save(assinatura);

        return assinaturaMapper.toResponse(assinaturaSalva);
    }

}
