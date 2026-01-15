package br.com.fcoromoto.desafioglobo.service.usecase;

import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoAssinaturaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoCobrancaNaoEncontradaException;
import br.com.fcoromoto.desafioglobo.exception.CobrancaPagamentoCobrancaNaoPendenteException;
import br.com.fcoromoto.desafioglobo.gateway.PagamentoGateway;
import br.com.fcoromoto.desafioglobo.repository.AssinaturaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CobrancaPagamentoService {



    private final AssinaturaRepository assinaturaRepository;
    private final PagamentoGateway pagamentoGateway;
    private final AssinaturaService assinaturaService;

    @Transactional
    public void executar(UUID assinaturaId, UUID cobrancaId) {
        log.info("Processando pagamento da cobrança. assinaturaId={}, cobrancaId={}", assinaturaId, cobrancaId);

        // 1) Buscar Assinatura
        var assinatura = assinaturaRepository.findById(assinaturaId)
                .orElseThrow(CobrancaPagamentoAssinaturaNaoEncontradaException::new);

        // 2) Validar se assinatura esta aguardando pagamento
        if (assinatura.isNotAguardandoPagamento()) {
            throw new CobrancaPagamentoAssinaturaNaoAguardandoPagamentoException();
        }

        // 3) Recuperar cobrança associada
        var cobranca = assinatura.getCobranca(cobrancaId)
                .orElseThrow(CobrancaPagamentoCobrancaNaoEncontradaException::new);

        // 4) Validar se cobrança esta com status pendente
        if (cobranca.isNotPendente()) {
            throw new CobrancaPagamentoCobrancaNaoPendenteException();
        }

        // 5) Processar pagamento via gateway
        var resultadoPagamento = pagamentoGateway.processar(cobranca);

        final LocalDateTime hoje = LocalDateTime.now();

        switch (resultadoPagamento){
            case SISTEMA_INDISPONIVEL -> {
                assinaturaService.atualizarAssinaturaQuandoErroSistemaIndisponivel(assinaturaId, cobrancaId, hoje, cobranca, assinatura);
                throw new RuntimeException("Sistema de pagamento indisponível.");
            }

            case PAGAMENTO_RECUSADO -> {
                assinaturaService.atualizarAssinaturaQuandoErroPagamentoNaoAprovado(assinaturaId, cobrancaId, hoje, cobranca, assinatura);
                return;
            }

            case PAGAMENTO_APROVADO -> {
                assinaturaService.atualizarAssinaturaQuandoPagamentoAprovado(assinaturaId, cobrancaId, assinatura, cobranca, hoje);
                return;

            }
        }

    }


}
