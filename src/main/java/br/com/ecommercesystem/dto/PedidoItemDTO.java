package br.com.ecommercesystem.dto;

import lombok.*;
import java.math.BigDecimal;
import java.util.UUID;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class PedidoItemDTO {
    private UUID produtoId;
    private Integer quantidade;
    private BigDecimal subtotal;
}