package br.com.fcoromoto.desafioglobo.model.pagamento;

import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "pagamento_tentativas",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "ux_tentativas_cobranca_numero",
                        columnNames = {"cobranca_id", "numero_tentativa"}
                )
        },
        indexes = {
                @Index(name = "ix_tentativas_cobranca", columnList = "cobranca_id"),
                @Index(name = "ix_tentativas_processada_em", columnList = "processada_em")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagamentoTentativa {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cobranca_id", nullable = false)
    private Cobranca cobranca;

    @NotNull
    @Min(1)
    @Column(name = "numero_tentativa", nullable = false)
    private Integer numeroTentativa;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusPagamentoTentativa status;

    @Column(name = "erro_codigo")
    private String erroCodigo;

    @Column(name = "erro_mensagem")
    private String erroMensagem;

    @Column(name = "provedor")
    private String provedor;

    @Column(name = "correlation_id")
    private String correlationId;

    @Column(name = "processada_em", nullable = false)
    private LocalDateTime processadaEm;

    @PrePersist
    protected void onCreate() {
        if (this.processadaEm == null) {
            this.processadaEm = LocalDateTime.now();
        }

        if (this.status == StatusPagamentoTentativa.SUCESSO) {
            this.erroCodigo = null;
            this.erroMensagem = null;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (this.status == StatusPagamentoTentativa.SUCESSO) {
            this.erroCodigo = null;
            this.erroMensagem = null;
        }
    }
}
