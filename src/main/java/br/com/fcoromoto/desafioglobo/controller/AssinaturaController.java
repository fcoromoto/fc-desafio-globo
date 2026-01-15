package br.com.fcoromoto.desafioglobo.controller;

import br.com.fcoromoto.desafioglobo.dto.AssinaturaResponse;
import br.com.fcoromoto.desafioglobo.dto.CriarAssinaturaRequest;
import br.com.fcoromoto.desafioglobo.service.usecase.AssinaturaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.UUID;

@Tag(name = "Assinaturas", description = "Endpoints para criação e consulta de assinaturas.")
@RestController
@RequestMapping("/v1")
@RequiredArgsConstructor
public class AssinaturaController {

    private final AssinaturaService assinaturaService;

    @Operation(
            summary = "Criar assinatura",
            description = "Cria uma assinatura ATIVA para o usuário. Um usuário só pode ter uma assinatura ATIVA."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Assinatura criada com sucesso",
            content = @Content(schema = @Schema(implementation = AssinaturaResponse.class))
    )
    @ApiResponse(responseCode = "400", description = "Plano inválido / dados inválidos", content = @Content)
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    @ApiResponse(responseCode = "409", description = "Usuário já possui assinatura ativa", content = @Content)
    @PostMapping("/usuarios/{usuarioId}/assinaturas")
    public ResponseEntity<AssinaturaResponse> criarAssinatura(
            @PathVariable UUID usuarioId,
            @Valid @RequestBody CriarAssinaturaRequest request
    ) {

        var response = assinaturaService.criarAssinatura(usuarioId, request.getPlano());

        return ResponseEntity
                .created(URI.create("/v1/usuarios/" + usuarioId + "/assinaturas/" + response.getId()))
                .body(response);
    }

    @Operation(
            summary = "Consultar assinatura ativa",
            description = "Retorna a assinatura ATIVA de um usuário."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Assinatura ativa encontrada",
            content = @Content(schema = @Schema(implementation = AssinaturaResponse.class))
    )
    @ApiResponse(responseCode = "404", description = "Usuário não possui assinatura ativa", content = @Content)
    @GetMapping("/usuarios/{usuarioId}/assinaturas/ativa")
    public ResponseEntity<AssinaturaResponse> buscarAssinaturaAtiva(@PathVariable UUID usuarioId) {

        var response = assinaturaService.buscarAssinaturaAtiva(usuarioId);

        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Cancelar assinatura",
            description = "Cancela a assinatura ATIVA do usuário. Se cancelada antes da expiração, o usuário mantém acesso até o fim do ciclo."
    )
    @ApiResponse(responseCode = "200", description = "Assinatura cancelada com sucesso", content = @Content(schema = @Schema(implementation = AssinaturaResponse.class)))
    @ApiResponse(responseCode = "404", description = "Usuário não possui assinatura ativa", content = @Content)
    @DeleteMapping("/usuarios/{usuarioId}/assinaturas/ativa")
    public ResponseEntity<AssinaturaResponse> cancelarAssinatura(
            @PathVariable UUID usuarioId,
            @RequestParam(required = false) String motivo
    ) {
        var response = assinaturaService.cancelarAssinatura(usuarioId, motivo);
        return ResponseEntity.ok(response);
    }
}
