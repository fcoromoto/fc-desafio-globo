package br.com.fcoromoto.desafioglobo.service.event.publisher;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import br.com.fcoromoto.desafioglobo.event.AssinaturaCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.EventType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Component
public class AssinaturaCriadaEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAfterCommit(AssinaturaCriadaEvent event) {
        var assinaturaId = event.getAssinaturaId();

        log.info("Publicando evento AssinaturaCriada após commit para assinaturaId={}", assinaturaId);

        publicarEvento(assinaturaId);
    }

    private void publicarEvento(UUID assinaturaId) {
        var assinaturaCriadaEvent = new AssinaturaCriadaEvent(
                UUID.randomUUID(),
                EventType.ASSINATURA_CRIADA.name(),
                Instant.now(),
                assinaturaId
        );
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, assinaturaCriadaEvent);
    }
}

