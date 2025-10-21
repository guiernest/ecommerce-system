package br.com.ecommercesystem.persistence.repository.elasticsearch;

import br.com.ecommercesystem.persistence.entity.Produto;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IProdutoSearchRepository extends ElasticsearchRepository<Produto, UUID> {
}
