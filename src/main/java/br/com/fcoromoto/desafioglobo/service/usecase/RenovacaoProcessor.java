package br.com.fcoromoto.desafioglobo.service.usecase;

import br.com.fcoromoto.desafioglobo.event.CobrancaPagamentoCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.EventType;
import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLock;
import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLockId;
import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import br.com.fcoromoto.desafioglobo.model.cobranca.StatusCobranca;
import br.com.fcoromoto.desafioglobo.repository.AssinaturaRepository;
import br.com.fcoromoto.desafioglobo.repository.RenovacaoLockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class RenovacaoProcessor {

    private final AssinaturaRepository assinaturaRepository;
    private final RenovacaoLockRepository renovacaoLockRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void processarRenovacao(UUID assinaturaId) {
        var assinatura = assinaturaRepository.findById(assinaturaId)
                .orElseThrow(() -> new IllegalStateException("Assinatura nao encontrada: " + assinaturaId));

        var dataVencimento = assinatura.getDataExpiracao();
        if (dataVencimento == null) {
            log.warn("Assinatura {} sem data de expiracao, pulando" , assinaturaId);
            return;
        }

        var existeLock = renovacaoLockRepository.existsByIdAssinaturaIdAndIdDataVencimento(assinaturaId, dataVencimento);
        if (existeLock) {
            log.info("Renovacao já processada/lock existe para assinatura={}, dataVencimento={}", assinaturaId, dataVencimento);
            return;
        }

        var lockId = new RenovacaoLockId(assinaturaId, dataVencimento);
        var lock = RenovacaoLock.builder()
                .id(lockId)
                .assinatura(assinatura)
                .criadoEm(LocalDateTime.now())
                .build();

        renovacaoLockRepository.save(lock);

        var cobranca = Cobranca.builder()
                .assinatura(assinatura)
                .competencia(dataVencimento)
                .vencimentoEm(dataVencimento)
                .valorCentavos(assinatura.getPlano().getValorMensalCentavos())
                .status(StatusCobranca.PENDENTE)
                .build();

        assinatura.addCobranca(cobranca);

        var assinaturaSalva = assinaturaRepository.save(assinatura);

        var event = new CobrancaPagamentoCriadaEvent(
                UUID.randomUUID(),
                EventType.COBRANCA_PAGAMENTO_CRIADA.name(),
                Instant.now(),
                assinaturaSalva.getId(),
                cobranca.getId()
        );
        applicationEventPublisher.publishEvent(event);

        log.info("Renovacao agendada para assinatura={}, cobrancaId={}", assinaturaId, cobranca.getId());
    }
}
