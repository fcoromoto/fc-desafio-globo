package br.com.fcoromoto.desafioglobo.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(name = "UsuarioResponse", description = "Resposta com dados do usuário cadastrado.")
public class UsuarioResponseDTO {

    @Schema(description = "Identificador do usuário.", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;

    @Schema(description = "Nome do usuário.", example = "Fulano da Silva")
    private String nome;

    @Schema(description = "E-mail do usuário.", example = "fulano@email.com")
    private String email;

    @Schema(description = "Documento do usuário (se informado).", example = "12345678900")
    private String documento;
}
