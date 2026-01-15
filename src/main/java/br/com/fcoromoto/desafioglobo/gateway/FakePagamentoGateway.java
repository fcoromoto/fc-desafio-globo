package br.com.fcoromoto.desafioglobo.gateway;

import br.com.fcoromoto.desafioglobo.dto.StatusResultadoPagamento;
import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;
import br.com.fcoromoto.desafioglobo.model.plano.Plano;
import br.com.fcoromoto.desafioglobo.model.plano.PlanoCodigo;
import org.springframework.stereotype.Component;

@Component
public class FakePagamentoGateway implements PagamentoGateway {

    @Override
    public StatusResultadoPagamento processar(Cobranca cobranca) {
        var plano = cobranca.getAssinatura().getPlano().getCodigo();

        if (PlanoCodigo.PREMIUM.equals(plano)) {
            return StatusResultadoPagamento.SISTEMA_INDISPONIVEL;
        }

        if (PlanoCodigo.FAMILIA.equals(plano)) {
            return StatusResultadoPagamento.PAGAMENTO_RECUSADO;
        }

        return StatusResultadoPagamento.PAGAMENTO_APROVADO;


    }
}
