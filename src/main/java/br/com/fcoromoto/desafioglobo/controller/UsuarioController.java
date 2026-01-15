package br.com.fcoromoto.desafioglobo.controller;

import br.com.fcoromoto.desafioglobo.dto.CriarUsuarioRequest;
import br.com.fcoromoto.desafioglobo.dto.UsuarioResponseDTO;
import br.com.fcoromoto.desafioglobo.service.usecase.UsuarioService;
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

@Tag(name = "Usuários", description = "Endpoints para cadastro e consulta de usuários.")
@RestController
@RequestMapping("/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @Operation(
            summary = "Cadastrar usuário",
            description = "Cria um novo usuário. O e-mail deve ser único."
    )
    @ApiResponse(
            responseCode = "201",
            description = "Usuário criado com sucesso",
            content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))
    )
    @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content)
    @ApiResponse(responseCode = "409", description = "E-mail já cadastrado", content = @Content)
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> criar(@Valid @RequestBody CriarUsuarioRequest request) {
        var usuario = usuarioService.criar(request);

        return ResponseEntity
                .created(URI.create("/v1/usuarios/" + usuario.getId()))
                .body(usuario);
    }

    @Operation(
            summary = "Buscar usuário por ID",
            description = "Retorna os dados de um usuário pelo seu identificador."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Usuário encontrado",
            content = @Content(schema = @Schema(implementation = UsuarioResponseDTO.class))
    )
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    @GetMapping("/{usuarioId}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable String usuarioId) {
        var usuario = usuarioService.buscarPorId(UUID.fromString(usuarioId));

        return ResponseEntity.ok(usuario);
    }

    @Operation(
            summary = "Deletar usuário por ID",
            description = "Deleta um usuário pelo seu identificador."
    )
    @ApiResponse(
            responseCode = "204",
            description = "Usuário deletado com sucesso"
    )
    @ApiResponse(responseCode = "404", description = "Usuário não encontrado", content = @Content)
    @DeleteMapping("/{usuarioId}")
    public ResponseEntity<Void> deletarPorId(@PathVariable String usuarioId) {
        usuarioService.deletarUsuario(UUID.fromString(usuarioId));
        return ResponseEntity.noContent().build();
    }
}
