package br.com.fcoromoto.desafioglobo.repository;

import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import br.com.fcoromoto.desafioglobo.model.pagamento.PagamentoTentativa;
import br.com.fcoromoto.desafioglobo.model.pagamento.StatusPagamentoTentativa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PagamentoTentativaRepository extends JpaRepository<PagamentoTentativa, UUID> {

    List<PagamentoTentativa> findAllByCobrancaOrderByNumeroTentativaAsc(Cobranca cobranca);

    Optional<PagamentoTentativa> findByCobrancaAndNumeroTentativa(Cobranca cobranca, Integer numeroTentativa);

    long countByCobrancaAndStatus(Cobranca cobranca, StatusPagamentoTentativa status);

    long countByCobrancaAndStatusAndNumeroTentativaLessThanEqual(
            Cobranca cobranca,
            StatusPagamentoTentativa status,
            Integer numeroTentativa
    );
}
