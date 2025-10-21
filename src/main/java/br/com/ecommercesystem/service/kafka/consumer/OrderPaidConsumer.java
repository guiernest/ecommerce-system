package br.com.ecommercesystem.service.kafka.consumer;


import br.com.ecommercesystem.dto.PedidoDTO;
import br.com.ecommercesystem.service.pedido.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderPaidConsumer {
    private final PedidoService pedidoService;

    @KafkaListener(topics = "order.paid", groupId = "ecommerce-group")
    public void consume(PedidoDTO pedidoDTO) {
        // Atualizar o estoque dos produtos envolvidos
        pedidoService.atualizarEstoque(pedidoDTO);
    }
}