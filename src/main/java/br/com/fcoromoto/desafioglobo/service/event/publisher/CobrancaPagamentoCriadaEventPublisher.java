package br.com.fcoromoto.desafioglobo.service.event.publisher;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import br.com.fcoromoto.desafioglobo.event.AssinaturaCriadaEvent;
import br.com.fcoromoto.desafioglobo.event.CobrancaPagamentoCriadaEvent;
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
public class CobrancaPagamentoCriadaEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onAfterCommit(CobrancaPagamentoCriadaEvent event) {
        var assinaturaId = event.getAssinaturaId();
        var cobrancaId = event.getCobrancaId();

        log.info("Publicando evento CobrancaPagamentoCriada após commit para assinaturaId={} e cobrancaId={}"
                , assinaturaId, cobrancaId);

        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.COBRANCA_ROUTING_KEY, event);
    }
}

