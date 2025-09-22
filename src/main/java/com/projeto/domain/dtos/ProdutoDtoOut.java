package com.projeto.domain.dtos;

import java.util.UUID;

import lombok.Data;

@Data
public class ProdutoDtoOut {
    private UUID id;
    private String nome;
    private String descricao;
    private double preco;
    private int quantidadeEstoque;
    private UUID fornecedorId;
}