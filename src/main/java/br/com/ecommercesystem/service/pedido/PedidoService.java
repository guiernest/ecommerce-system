package br.com.ecommercesystem.service.pedido;

import br.com.ecommercesystem.dto.PedidoDTO;
import br.com.ecommercesystem.dto.PedidoItemDTO;
import br.com.ecommercesystem.persistence.entity.Pedido;
import br.com.ecommercesystem.persistence.entity.PedidoItem;
import br.com.ecommercesystem.persistence.entity.Produto;
import br.com.ecommercesystem.persistence.entity.Usuario;
import br.com.ecommercesystem.enums.EPedidoStatus;
import br.com.ecommercesystem.mapper.PedidoMapper;
import br.com.ecommercesystem.persistence.repository.jpa.IPedidoRepository;
import br.com.ecommercesystem.persistence.repository.jpa.IProdutoRepository;
import br.com.ecommercesystem.persistence.repository.elasticsearch.IProdutoSearchRepository;
import br.com.ecommercesystem.service.kafka.producer.OrderPaidProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final IPedidoRepository pedidoRepository;
    private final IProdutoRepository produtoRepository;
    private final PedidoMapper pedidoMapper;
    private final OrderPaidProducer orderPaidProducer;
    private final IProdutoSearchRepository produtoSearchRepository;

    @Transactional
    public PedidoDTO criarPedido(PedidoDTO pedidoDTO) {
        // 1. Verificar estoque de cada produto
        AtomicBoolean estoqueSuficiente = new AtomicBoolean(true);

        // Busque os produtos e calcule subtotais
        List<PedidoItem> itens = pedidoDTO.getItens().stream().map(itemDTO -> {
            Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + itemDTO.getProdutoId()));

            if (produto.getQuantidadeEstoque() < itemDTO.getQuantidade()) {
                estoqueSuficiente.set(false);
            }

            BigDecimal subtotal = produto.getPreco().multiply(BigDecimal.valueOf(itemDTO.getQuantidade()));

            PedidoItem item = new PedidoItem();
            item.setProduto(produto);
            item.setQuantidade(itemDTO.getQuantidade());
            item.setSubtotal(subtotal);
            return item;
        }).collect(Collectors.toList());

        // 2. Calcular valor total
        BigDecimal valorTotal = itens.stream()
            .map(PedidoItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 3. Se algum estoque insuficiente -> status CANCELADO
        EPedidoStatus status = estoqueSuficiente.get() ? EPedidoStatus.PENDENTE : EPedidoStatus.CANCELADO;

        // 4. Salvar pedido com status PENDENTE ou CANCELADO
        Pedido pedido = new Pedido();
        // supondo que you have set usuario no dto → buscar e definir
        Usuario usuario = new Usuario();
        usuario.setId(pedidoDTO.getUsuarioId());
        pedido.setUsuario(usuario);
        pedido.setItens(itens);
        pedido.setValorTotal(valorTotal);
        pedido.setStatus(status);

        pedido = pedidoRepository.save(pedido);

        // 5. Retornar DTO
        return pedidoMapper.toDto(pedido);
    }

    @Transactional
    public PedidoDTO pagarPedido(Long pedidoId) {
        // 1. Encontrar pedido, garantir status PENDENTE
        Pedido pedido = pedidoRepository.findById(pedidoId)
            .orElseThrow(() -> new RuntimeException("Pedido não encontrado: " + pedidoId));

        if (pedido.getStatus() != EPedidoStatus.PENDENTE) {
            throw new RuntimeException("Só pedidos no status PENDENTE podem ser pagos.");
        }

        // 2. Marcar como PAGO
        pedido.setStatus(EPedidoStatus.PAGO);
        pedido = pedidoRepository.save(pedido);

        // 3. Emitir evento via Kafka (order.paid)
        PedidoDTO dto = pedidoMapper.toDto(pedido);
        orderPaidProducer.sendOrderPaidEvent(dto);

        // 4. Retornar DTO
        return dto;
    }

    @Transactional
    public void atualizarEstoque(PedidoDTO pedidoDTO) {
        for (PedidoItemDTO itemDTO : pedidoDTO.getItens()) {
            Produto produto = produtoRepository.findById(itemDTO.getProdutoId())
                    .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + itemDTO.getProdutoId()));

            int novaQuantidade = produto.getQuantidadeEstoque() - itemDTO.getQuantidade();

            if (novaQuantidade < 0) {
                throw new RuntimeException("Estoque insuficiente para o produto: " + produto.getNome());
            }

            produto.setQuantidadeEstoque(novaQuantidade);
            produto.setDataAtualizacao(Instant.now());

            produtoRepository.save(produto);
            produtoSearchRepository.save(produto);
        }
    }

    public List<PedidoDTO> listarPorUsuario(Long usuarioId) {
        List<Pedido> pedidos = pedidoRepository.findByUsuarioId(usuarioId);
        return pedidos.stream().map(pedidoMapper::toDto).collect(Collectors.toList());
    }
}
