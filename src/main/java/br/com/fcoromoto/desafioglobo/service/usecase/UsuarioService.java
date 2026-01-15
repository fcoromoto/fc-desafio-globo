package br.com.fcoromoto.desafioglobo.service.usecase;

import br.com.fcoromoto.desafioglobo.dto.CriarUsuarioRequest;
import br.com.fcoromoto.desafioglobo.dto.UsuarioResponseDTO;
import br.com.fcoromoto.desafioglobo.exception.UsuarioNaoEncontradoException;
import br.com.fcoromoto.desafioglobo.mapper.UsuarioMapper;
import br.com.fcoromoto.desafioglobo.repository.UsuarioRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

    @Transactional
    @CachePut(cacheNames = "usuario", key = "#result.id", unless = "#result == null")
    public UsuarioResponseDTO criar(CriarUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new DataIntegrityViolationException("Email já cadastrado");
        }

        var usuario = usuarioRepository.save(usuarioMapper.toEntity(request));
        var usuarioResponse = usuarioMapper.toDTO(usuario);

        log.info("Usuário criado com sucesso: {}", usuario.getEmail());

        return usuarioResponse;
    }

    @Cacheable(cacheNames = "usuario", key = "#usuarioId", unless = "#result == null")
    public UsuarioResponseDTO buscarPorId(UUID usuarioId) {
        var usuario = usuarioRepository.findById(usuarioId)
                .map(usuarioMapper::toDTO)
                .orElseThrow(() -> new UsuarioNaoEncontradoException(usuarioId));

        log.info("Usuário recuperado com sucesso: {}", usuario.getEmail());
        return usuario;
    }

    @Transactional
    @CacheEvict(cacheNames = "usuario", key = "#usuarioId")
    public void deletarUsuario(UUID usuarioId) {
        if (!usuarioRepository.existsById(usuarioId)) {
            throw new UsuarioNaoEncontradoException(usuarioId);
        }
        usuarioRepository.deleteById(usuarioId);
        log.info("Usuário deletado com sucesso: {}", usuarioId);
    }

}