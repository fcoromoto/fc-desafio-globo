package br.com.fcoromoto.desafioglobo.gateway;

import br.com.fcoromoto.desafioglobo.dto.StatusResultadoPagamento;
import br.com.fcoromoto.desafioglobo.model.cobranca.Cobranca;

public interface PagamentoGateway {

    StatusResultadoPagamento processar(Cobranca cobranca);
}
