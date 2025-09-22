package com.projeto.domain.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projeto.domain.entities.Produto;

public interface ProdutoRepository extends JpaRepository<Produto, UUID> {
    
}
