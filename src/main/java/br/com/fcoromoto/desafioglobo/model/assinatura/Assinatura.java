package br.com.fcoromoto.desafioglobo.model.assinatura;

import br.com.fcoromoto.desafioglobo.model.plano.Plano;
import br.com.fcoromoto.desafioglobo.model.usuario.Usuario;
import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLock;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(
        name = "assinaturas",
        indexes = {
                @Index(
                        name = "ix_assinaturas_status_data_expiracao",
                        columnList = "status, data_expiracao"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assinatura {

    @Id
    @GeneratedValue
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "plano_id", nullable = false)
    private Plano plano;

    @NotNull
    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @NotNull
    @Column(name = "data_expiracao", nullable = false)
    private LocalDate dataExpiracao;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StatusAssinatura status;

    @Column(name = "cancelada_em")
    private LocalDateTime canceladaEm;

    @Column(name = "motivo_suspensao")
    private String motivoSuspensao;

    @NotNull
    @Min(0)
    @Column(name = "falhas_renovacao_consecutivas", nullable = false)
    private Integer falhasRenovacaoConsecutivas;

    @Version
    @Column(name = "versao", nullable = false)
    private Integer versao;

    @Builder.Default
    @OneToMany(mappedBy = "assinatura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<Cobranca> cobrancas = new LinkedHashSet<>();

    @Builder.Default
    @OneToMany(mappedBy = "assinatura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<AssinaturaEvento> eventos = new LinkedHashSet<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @Builder.Default
    @OneToMany(mappedBy = "assinatura", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<RenovacaoLock> renovacoes = new LinkedHashSet<>();

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();

        this.criadoEm = now;
        this.atualizadoEm = now;

        if (this.status == null) {
            this.status = StatusAssinatura.AGUARDANDO_PAGAMENTO;
        }

        if (this.falhasRenovacaoConsecutivas == null) {
            this.falhasRenovacaoConsecutivas = 0;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.atualizadoEm = LocalDateTime.now();
    }

    public boolean isAguardandoPagamento() {
        return this.status == StatusAssinatura.AGUARDANDO_PAGAMENTO;
    }

    public boolean isNotAguardandoPagamento() {
        return !this.isAguardandoPagamento();
    }

    public boolean isAtiva() {
        return this.status == StatusAssinatura.ATIVA;
    }

    public void addCobranca(Cobranca cobranca) {
        if (cobranca == null) return;
        this.cobrancas.add(cobranca);
        cobranca.setAssinatura(this);
    }

    public void removeCobranca(Cobranca cobranca) {
        if (cobranca == null) return;
        this.cobrancas.remove(cobranca);
        cobranca.setAssinatura(null);
    }

    public void addEvento(AssinaturaEvento evento) {
        if (evento == null) return;
        this.eventos.add(evento);
        evento.setAssinatura(this);
    }

    public void removeEvento(AssinaturaEvento evento) {
        if (evento == null) return;
        this.eventos.remove(evento);
        evento.setAssinatura(null);
    }

    public Optional<Cobranca> getCobranca(UUID cobrancaId) {
        return this.cobrancas.stream()
                .filter(c -> c.getId().equals(cobrancaId))
                .findFirst();
    }

    public void addRenovacaoLock(RenovacaoLock lock) {
        if (lock == null) return;
        this.renovacoes.add(lock);
        lock.setAssinatura(this);
    }

    public void removeRenovacaoLock(RenovacaoLock lock) {
        if (lock == null) return;
        this.renovacoes.remove(lock);
        lock.setAssinatura(null);
    }

}
