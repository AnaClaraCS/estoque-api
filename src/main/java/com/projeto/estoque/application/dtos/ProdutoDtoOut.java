package com.projeto.estoque.application.dtos;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Data;

@Data
public class ProdutoDtoOut {
    private UUID id;
    private String nome;
    private BigDecimal preco;
    private int quantidade;
    private UUID fornecedorId;
}