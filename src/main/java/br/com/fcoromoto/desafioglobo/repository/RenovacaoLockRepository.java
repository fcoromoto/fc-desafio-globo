package br.com.fcoromoto.desafioglobo.repository;


import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLock;
import br.com.fcoromoto.desafioglobo.model.renovacao.RenovacaoLockId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.UUID;

public interface RenovacaoLockRepository extends JpaRepository<RenovacaoLock, RenovacaoLockId> {

    boolean existsByIdAssinaturaIdAndIdDataVencimento(UUID assinaturaId, LocalDate dataVencimento);
}
