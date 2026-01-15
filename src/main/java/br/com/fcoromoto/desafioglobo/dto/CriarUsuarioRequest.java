package br.com.fcoromoto.desafioglobo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "CriarUsuarioRequest", description = "Payload para cadastro de usuário.")
public class CriarUsuarioRequest {

    @NotBlank
    @Size(max = 200)
    @Schema(description = "Nome completo do usuário.", example = "Fulano da Silva", maxLength = 200, requiredMode = Schema.RequiredMode.REQUIRED)
    private String nome;

    @NotBlank
    @Email
    @Size(max = 320)
    @Schema(description = "E-mail do usuário (único).", example = "fulano@email.com", maxLength = 320, requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Size(max = 50)
    @Schema(description = "Documento do usuário (opcional).", example = "12345678900", maxLength = 50)
    private String documento;
}
