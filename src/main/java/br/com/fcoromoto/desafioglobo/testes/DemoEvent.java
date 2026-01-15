package br.com.fcoromoto.desafioglobo.testes;

import java.time.Instant;

public record DemoEvent(
        String id,
        String type,
        String payload,
        Instant createdAt
) {}
