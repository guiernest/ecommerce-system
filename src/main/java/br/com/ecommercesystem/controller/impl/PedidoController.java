package br.com.ecommercesystem.controller.impl;

import br.com.ecommercesystem.controller.IPedidoController;
import br.com.ecommercesystem.dto.PedidoDTO;
import br.com.ecommercesystem.service.pedido.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
public class PedidoController implements IPedidoController {

    private final PedidoService pedidoService;

    @PostMapping
    public ResponseEntity<PedidoDTO> criarPedido(@RequestBody PedidoDTO dto,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        // Supondo que você extrai o ID do usuário a partir de userDetails
        Long usuarioId = Long.valueOf(userDetails.getUsername()); // ou extraia de forma adequada
        dto.setUsuarioId(usuarioId);
        PedidoDTO criado = pedidoService.criarPedido(dto);
        return ResponseEntity.ok(criado);
    }

    @PostMapping("/{id}/pagar")
    public ResponseEntity<PedidoDTO> pagarPedido(@PathVariable("id") Long pedidoId,
                                                 @AuthenticationPrincipal UserDetails userDetails) {
        // Verificação adicional de usuário pode ser feita aqui se necessário
        PedidoDTO pago = pedidoService.pagarPedido(pedidoId);
        return ResponseEntity.ok(pago);
    }

    @GetMapping
    public ResponseEntity<List<PedidoDTO>> listarPorUsuario(@AuthenticationPrincipal UserDetails userDetails) {
        Long usuarioId = Long.valueOf(userDetails.getUsername());
        List<PedidoDTO> lista = pedidoService.listarPorUsuario(usuarioId);
        return ResponseEntity.ok(lista);
    }

}
