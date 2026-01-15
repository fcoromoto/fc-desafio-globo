package br.com.fcoromoto.desafioglobo.model.plano;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "planos",
        uniqueConstraints = {
                @UniqueConstraint(name = "ux_planos_codigo", columnNames = "codigo")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Plano {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "codigo", nullable = false, length = 30)
    private PlanoCodigo codigo;

    @NotNull
    @Min(1)
    @Column(name = "valor_mensal_centavos", nullable = false)
    private Integer valorMensalCentavos;

    @NotNull
    @Column(name = "ativo", nullable = false)
    private Boolean ativo;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    protected void onCreate() {
        if (this.ativo == null) {
            this.ativo = true;
        }
        this.criadoEm = LocalDateTime.now();
    }
}
