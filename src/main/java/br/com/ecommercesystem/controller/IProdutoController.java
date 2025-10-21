package br.com.ecommercesystem.controller;

import br.com.ecommercesystem.dto.ProdutoDTO;
import org.springframework.http.ResponseEntity;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public interface IProdutoController {
    ResponseEntity<List<ProdutoDTO>> buscar(String nome, String categoria, BigDecimal precoMin, BigDecimal precoMax);
    ResponseEntity<ProdutoDTO> criar(ProdutoDTO dto);
    ResponseEntity<ProdutoDTO> atualizar(UUID id, ProdutoDTO dto);
    ResponseEntity<Void> deletar(UUID id);
}
