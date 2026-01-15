package br.com.fcoromoto.desafioglobo.dto;

import br.com.fcoromoto.desafioglobo.model.plano.PlanoCodigo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "CriarAssinaturaRequest", description = "Payload para criação de assinatura de um usuário.")
public class CriarAssinaturaRequest {

    @NotNull
    @Schema(
            description = "Plano desejado para a assinatura.",
            example = "PREMIUM",
            requiredMode = Schema.RequiredMode.REQUIRED,
            allowableValues = {"BASICO", "PREMIUM", "FAMILIA"}
    )
    private PlanoCodigo plano;
}
