package br.com.ecommercesystem.dto;

import br.com.ecommercesystem.enums.EPedidoStatus;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PedidoDTO {
    private Long id;
    private Long usuarioId;
    private List<PedidoItemDTO> itens;
    private BigDecimal valorTotal;
    private EPedidoStatus status;
    private Instant dataCriacao;
}