package br.com.fcoromoto.desafioglobo.model.cobranca;

import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import br.com.fcoromoto.desafioglobo.model.pagamento.PagamentoTentativa;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(
        name = "cobrancas",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "ux_cobrancas_assinatura_competencia",
                        columnNames = {"assinatura_id", "competencia"}
                )
        },
        indexes = {
                @Index(name = "ix_cobrancas_vencimento_status", columnList = "vencimento_em, status"),
                @Index(name = "ix_cobrancas_assinatura", columnList = "assinatura_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Cobranca {

    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assinatura_id", nullable = false)
    private Assinatura assinatura;

    @NotNull
    @Column(name = "competencia", nullable = false)
    private LocalDate competencia;

    @NotNull
    @Min(1)
    @Column(name = "valor_centavos", nullable = false)
    private Integer valorCentavos;

    @NotNull
    @Column(name = "vencimento_em", nullable = false)
    private LocalDate vencimentoEm;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusCobranca status;

    @Column(name = "pago_em")
    private LocalDateTime pagoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Builder.Default
    @OneToMany(mappedBy = "cobranca", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<PagamentoTentativa> pagamentoTentativas = new LinkedHashSet<>();

    @PrePersist
    protected void onCreate() {
        this.criadoEm = LocalDateTime.now();

        if (this.status == null) {
            this.status = StatusCobranca.PENDENTE;
        }

        if (this.status == StatusCobranca.PAGO && this.pagoEm == null) {
            this.pagoEm = LocalDateTime.now();
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (this.status == StatusCobranca.PAGO && this.pagoEm == null) {
            this.pagoEm = LocalDateTime.now();
        }

        if (this.status != StatusCobranca.PAGO && this.pagoEm != null) {
            this.pagoEm = null;
        }
    }

    public boolean isPendente() {
        return StatusCobranca.PENDENTE.equals(this.status) ;
    }

    public boolean isNotPendente(){
        return !isPendente();
    }

    public void addPagamentoTentativa(PagamentoTentativa pagamentoTentativa) {
        if (pagamentoTentativa == null) return;
        this.pagamentoTentativas.add(pagamentoTentativa);
        pagamentoTentativa.setCobranca(this);
    }

    public void removePagamentoTentativa(PagamentoTentativa pagamentoTentativa) {
        if (pagamentoTentativa == null) return;
        this.pagamentoTentativas.remove(pagamentoTentativa);
        pagamentoTentativa.setCobranca(null);
    }

    // pegar o numero de tentativas de pagamento ( max pagamentotentativa.numeroTentativa)
    public Integer getNumeroTentativasPagamento() {
        return this.pagamentoTentativas.stream()
                .mapToInt(PagamentoTentativa::getNumeroTentativa)
                .max()
                .orElse(0);
    }

}
