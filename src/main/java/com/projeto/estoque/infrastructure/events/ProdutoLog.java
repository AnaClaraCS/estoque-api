package com.projeto.estoque.infrastructure.events;

import java.time.LocalDate;
import java.util.UUID;

import lombok.Data;

@Data
public class ProdutoLog {
    private UUID id;
    private String nome;
    private double preco;
    private int quantidade;
    private UUID fornecedorId;
    private String fornecedorNome;
    private LocalDate timestamp;
}

