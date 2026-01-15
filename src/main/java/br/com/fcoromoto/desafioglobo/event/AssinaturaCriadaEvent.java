package br.com.fcoromoto.desafioglobo.event;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AssinaturaCriadaEvent {
    private UUID eventId;
    private String eventType;
    private Instant occurredAt;
    private UUID assinaturaId;
}

