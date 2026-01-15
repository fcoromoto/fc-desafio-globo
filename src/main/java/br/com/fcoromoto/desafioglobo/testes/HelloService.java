package br.com.fcoromoto.desafioglobo.testes;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

@Slf4j
@AllArgsConstructor
@Service
public class HelloService {

    @Cacheable(value = "hello")
    public String getGreeting() {
        log.info("Generating greeting message");
        return "Hello, world";
    }
}

