package br.com.fcoromoto.desafioglobo.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CobrancaPagamentoCriadaEvent {
    private UUID eventId;
    private String eventType;
    private Instant occurredAt;
    private UUID assinaturaId;
    private UUID cobrancaId;
}

