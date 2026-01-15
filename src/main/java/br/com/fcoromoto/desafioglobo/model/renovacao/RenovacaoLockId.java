package br.com.fcoromoto.desafioglobo.model.renovacao;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.UUID;

@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RenovacaoLockId implements Serializable {

    @Column(name = "assinatura_id", nullable = false)
    private UUID assinaturaId;

    @Column(name = "data_vencimento", nullable = false)
    private LocalDate dataVencimento;
}
