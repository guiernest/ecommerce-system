package br.com.ecommercesystem.service.kafka.producer;

import br.com.ecommercesystem.dto.PedidoDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderPaidProducer {
    private final KafkaTemplate<String, PedidoDTO> kafkaTemplate;
    private static final String TOPIC = "order.paid";

    public void sendOrderPaidEvent(PedidoDTO pedidoDTO) {
        kafkaTemplate.send(TOPIC, pedidoDTO);
    }
}