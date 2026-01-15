package br.com.fcoromoto.desafioglobo.testes;

import br.com.fcoromoto.desafioglobo.configuration.RabbitConfig;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@AllArgsConstructor
@Component
public class DemoEventListener {

    @RabbitListener(queues = RabbitConfig.TEST_QUEUE)
    public void onMessage(DemoEvent event) {
        log.info("Evento consumido: id={} type={} payload={}", event.id(), event.type(), event.payload());
    }
}
