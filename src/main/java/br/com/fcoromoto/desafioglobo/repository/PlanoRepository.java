package br.com.fcoromoto.desafioglobo.repository;

import br.com.fcoromoto.desafioglobo.model.plano.Plano;
import br.com.fcoromoto.desafioglobo.model.plano.PlanoCodigo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PlanoRepository extends JpaRepository<Plano, UUID> {

    Optional<Plano> findByCodigo(PlanoCodigo codigo);
}