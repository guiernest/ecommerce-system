package br.com.ecommercesystem.persistence.repository.jpa;

import br.com.ecommercesystem.persistence.entity.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;

@Repository
public interface IPedidoRepository extends JpaRepository<Pedido, Long> {

    List<Pedido> findByUsuarioId(Long usuarioId);

    List<Pedido> findByDataCriacaoBetween(Instant inicio, Instant fim);

}