package br.com.fcoromoto.desafioglobo.mapper;

import br.com.fcoromoto.desafioglobo.dto.AssinaturaResponse;
import br.com.fcoromoto.desafioglobo.model.assinatura.Assinatura;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AssinaturaMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "plano.codigo", target = "plano")
    AssinaturaResponse toResponse(Assinatura assinatura);
}

