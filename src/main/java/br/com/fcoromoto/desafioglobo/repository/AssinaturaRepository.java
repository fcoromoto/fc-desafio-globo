package br.com.fcoromoto.desafioglobo.repository;

import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import br.com.fcoromoto.desafioglobo.model.assinatura.StatusAssinatura;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssinaturaRepository extends JpaRepository<Assinatura, UUID> {

    Optional<Assinatura> findByUsuarioIdAndStatus(UUID usuarioId, StatusAssinatura status);

    Optional<Assinatura> findByIdAndStatus(UUID id, StatusAssinatura status);

    List<Assinatura> findAllByStatusAndDataExpiracao(StatusAssinatura status, LocalDate dataExpiracao);

    @Query("""
        select a
        from Assinatura a
        where a.usuario.id = :usuarioId
          and a.status in ('ATIVA', 'SUSPENSA')
        order by a.dataExpiracao desc
        """)
    List<Assinatura> findUltimasAssinaturasDoUsuario(@Param("usuarioId") UUID usuarioId);

    // Retorna a assinatura mais recente (por dataExpiracao) do usuário que esteja ATIVA
    // ou CANCELADA (será filtrada no serviço para garantir que ainda não expirou).
    Optional<Assinatura> findTopByUsuarioIdAndStatusInOrderByDataExpiracaoDesc(UUID usuarioId, List<StatusAssinatura> statuses);
}
