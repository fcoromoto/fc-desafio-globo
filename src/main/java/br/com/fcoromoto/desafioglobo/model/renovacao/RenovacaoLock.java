package br.com.fcoromoto.desafioglobo.model.renovacao;

import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "renovacao_lock")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RenovacaoLock {

    @EmbeddedId
    private RenovacaoLockId id;

    @NotNull
    @MapsId("assinaturaId") // associa o campo assinaturaId do EmbeddedId com esta relação
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assinatura_id", nullable = false)
    private Assinatura assinatura;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void onCreate() {
        if (this.criadoEm == null) {
            this.criadoEm = LocalDateTime.now();
        }
    }

    public static RenovacaoLock criar(Assinatura assinatura) {
        LocalDate dataRenovacao = LocalDate.now().plusMonths(1);
        RenovacaoLockId id = new RenovacaoLockId(assinatura.getId(), dataRenovacao);

        return RenovacaoLock.builder()
                .id(id)
                .assinatura(assinatura)
                .criadoEm(LocalDateTime.now())
                .build();
    }
}
