package br.com.ecommercesystem.mapper;

import br.com.ecommercesystem.dto.ProdutoDTO;
import br.com.ecommercesystem.persistence.entity.Produto;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ProdutoMapper {
    ProdutoDTO toDto(Produto entity);
    Produto toEntity(ProdutoDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateEntityFromDto(ProdutoDTO dto, @MappingTarget Produto entity);
}
