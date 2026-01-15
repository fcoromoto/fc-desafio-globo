package br.com.fcoromoto.desafioglobo.mapper;

import br.com.fcoromoto.desafioglobo.dto.CriarUsuarioRequest;
import br.com.fcoromoto.desafioglobo.dto.UsuarioResponseDTO;
import br.com.fcoromoto.desafioglobo.model.usuario.Usuario;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UsuarioMapper {

    Usuario toEntity(CriarUsuarioRequest request);

    UsuarioResponseDTO toDTO(Usuario usuario);
}

