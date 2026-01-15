package br.com.fcoromoto.desafioglobo.testes;

import io.swagger.v3.oas.annotations.Hidden;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@Hidden
@Slf4j
@AllArgsConstructor
@RestController
public class RabbitDemoController {

    private final DemoEventPublisher publisher;

    @PostMapping("/rabbit/publish")
    public DemoEvent publish(@RequestParam(defaultValue = "demo") String type,
                             @RequestParam(defaultValue = "hello") String payload) {

        DemoEvent event = new DemoEvent(UUID.randomUUID().toString(), type, payload, Instant.now());
        publisher.publish(event);
        return event;
    }
}
