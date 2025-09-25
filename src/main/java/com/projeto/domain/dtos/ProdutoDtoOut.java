package com.projeto.domain.dtos;

import java.util.UUID;

import lombok.Data;

@Data
public class ProdutoDtoOut {
    private UUID id;
    private String nome;
    private double preco;
    private int quantidade;
    private UUID fornecedorId;
}