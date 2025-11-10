package com.projeto.estoque.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projeto.estoque.domain.entities.Produto;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ProdutoRepository extends JpaRepository<Produto, UUID> {
    
    Page<Produto> findByFornecedorId(UUID fornecedorId, Pageable pageable);

}
