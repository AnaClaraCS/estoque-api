package com.projeto.estoque.infrastructure.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projeto.estoque.domain.entities.Fornecedor;

public interface FornecedorRepository extends JpaRepository<Fornecedor, UUID> {
    
}
