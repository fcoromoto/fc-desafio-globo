package br.com.fcoromoto.desafioglobo.dto;

import br.com.fcoromoto.desafioglobo.model.assinatura.StatusAssinatura;
import br.com.fcoromoto.desafioglobo.model.plano.PlanoCodigo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "AssinaturaResponse", description = "Resposta com os dados da assinatura do usuário.")
public class AssinaturaResponse {

    @Schema(description = "Identificador da assinatura.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;

    @Schema(description = "Identificador do usuário associado.", example = "d2719b6b-0ad4-4f62-9f6f-6bdfd6b2dd1e")
    private UUID usuarioId;

    @Schema(description = "Plano da assinatura.", example = "PREMIUM", allowableValues = {"BASICO", "PREMIUM", "FAMILIA"})
    private PlanoCodigo plano;

    @Schema(description = "Data de início da assinatura.", example = "2026-01-12")
    private LocalDate dataInicio;

    @Schema(description = "Data de expiração da assinatura (fim do ciclo).", example = "2026-02-12")
    private LocalDate dataExpiracao;

    @Schema(description = "Status atual da assinatura.", example = "ATIVA", allowableValues = {"ATIVA", "SUSPENSA", "CANCELADA"})
    private StatusAssinatura status;

    @Schema(description = "Observações adicionais sobre a assinatura.", example = "Assinatura criada com sucesso.")
    private String getObservacao() {
        if(StatusAssinatura.CANCELADA.equals(this.status) && LocalDate.now().isBefore(this.dataExpiracao)) {
            return "Assinatura ja cancelada porem esta ativa ate a data de expiração.";
        }
        return null;
    }


}
