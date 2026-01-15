package br.com.fcoromoto.desafioglobo.dto;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum StatusResultadoPagamento {

    SISTEMA_INDISPONIVEL(false),
    PAGAMENTO_APROVADO(true),
    PAGAMENTO_RECUSADO(false);

    private final boolean aprovado;
}
