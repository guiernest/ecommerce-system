package br.com.ecommercesystem.mapper;


import br.com.ecommercesystem.dto.PedidoDTO;
import br.com.ecommercesystem.dto.PedidoItemDTO;
import br.com.ecommercesystem.persistence.entity.Pedido;
import br.com.ecommercesystem.persistence.entity.PedidoItem;
import org.mapstruct.*;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PedidoMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    PedidoDTO toDto(Pedido entity);

    @Mapping(source = "produto.id", target = "produtoId")
    PedidoItemDTO toItemDto(PedidoItem entity);

    List<PedidoItemDTO> toItemDtos(List<PedidoItem> items);

    @Mapping(source = "usuarioId", target = "usuario.id")
    Pedido toEntity(PedidoDTO dto);

    @Mapping(source = "produtoId", target = "produto.id")
    PedidoItem toItemEntity(PedidoItemDTO dto);
}
