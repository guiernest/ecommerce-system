package br.com.ecommercesystem.service.produto;


import br.com.ecommercesystem.dto.ProdutoDTO;
import br.com.ecommercesystem.persistence.entity.Produto;
import br.com.ecommercesystem.mapper.ProdutoMapper;
import br.com.ecommercesystem.persistence.repository.jpa.IProdutoRepository;
import br.com.ecommercesystem.persistence.repository.elasticsearch.IProdutoSearchRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.query.Criteria;
import org.springframework.data.elasticsearch.core.query.CriteriaQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final IProdutoRepository produtoRepository;
    private final IProdutoSearchRepository produtoSearchRepository;
    private final ElasticsearchOperations elasticsearchOperations;
    private final ProdutoMapper produtoMapper;

    @Transactional
    public ProdutoDTO criar(ProdutoDTO dto) {
        Produto produto = produtoMapper.toEntity(dto);
        produto.setId(UUID.randomUUID());
        Produto salvo = produtoRepository.save(produto);
        produtoSearchRepository.save(salvo);
        return produtoMapper.toDto(salvo);
    }

    @Transactional
    public ProdutoDTO atualizar(UUID id, ProdutoDTO dto) {
        Produto existente = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
        produtoMapper.updateEntityFromDto(dto, existente);
        Produto atualizado = produtoRepository.save(existente);
        produtoSearchRepository.save(atualizado);
        return produtoMapper.toDto(atualizado);
    }

    @Transactional
    public void deletar(UUID id) {
        produtoRepository.deleteById(id);
        produtoSearchRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public ProdutoDTO buscarPorId(UUID id) {
        Produto produto = produtoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Produto não encontrado: " + id));
        return produtoMapper.toDto(produto);
    }

    @Transactional(readOnly = true)
    public List<ProdutoDTO> buscar(String nome, String categoria, BigDecimal precoMin, BigDecimal precoMax) {
        // por que: falhar cedo evita query inválida
        if (precoMin != null && precoMax != null && precoMin.compareTo(precoMax) > 0) {
            throw new IllegalArgumentException("precoMin não pode ser maior que precoMax");
        }

        Criteria criteria = new Criteria("quantidadeEstoque").greaterThan(0); // estoque positivo

        if (nome != null && !nome.isBlank()) {
            criteria = criteria.and(new Criteria("nome").fuzzy(nome));
        }

        if (categoria != null && !categoria.isBlank()) {
            criteria = criteria.and(new Criteria("categoria.keyword").is(categoria));
        }

        if (precoMin != null || precoMax != null) {
            Criteria preco = new Criteria("preco");
            if (precoMin != null) {
                preco = preco.greaterThanEqual(precoMin);
            }
            if (precoMax != null) {
                preco = preco.lessThanEqual(precoMax);
            }
            criteria = criteria.and(preco);
        }

        CriteriaQuery query = new CriteriaQuery(criteria);

        List<SearchHit<Produto>> hits = elasticsearchOperations.search(query, Produto.class).getSearchHits();

        return hits.stream()
                .map(hit -> produtoMapper.toDto(Objects.requireNonNull(hit.getContent())))
                .collect(Collectors.toList());
    }
}