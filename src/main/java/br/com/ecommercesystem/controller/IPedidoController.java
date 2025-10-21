package br.com.ecommercesystem.controller;

import br.com.ecommercesystem.dto.PedidoDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

public interface IPedidoController {
    ResponseEntity<PedidoDTO> criarPedido(PedidoDTO dto, UserDetails userDetails);
    ResponseEntity<PedidoDTO> pagarPedido(Long pedidoId, UserDetails userDetails);
    ResponseEntity<List<PedidoDTO>> listarPorUsuario(UserDetails userDetails);
}
