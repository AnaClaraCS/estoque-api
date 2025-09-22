package com.projeto.domain.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.projeto.domain.entities.Fornecedor;

public interface FornecedorRepository extends JpaRepository<Fornecedor, UUID> {
    
}
