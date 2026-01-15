package br.com.fcoromoto.desafioglobo.testes;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@AllArgsConstructor
@Service
public class DemoEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(DemoEvent event) {
        log.info("Publicando evento no RabbitMQ (test queue): id={} type={}", event.id(), event.type());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.TEST_ROUTING_KEY, event);
    }
}
