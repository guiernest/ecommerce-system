package br.com.ecommercesystem.persistence.repository.jpa;

import br.com.ecommercesystem.persistence.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface IProdutoRepository extends JpaRepository<Produto, UUID> {

}