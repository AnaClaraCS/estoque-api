package com.projeto.estoque.application.dtos;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProdutoDtoIn {

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 8, max = 100, message = "Nome deve ter entre 8 e 100 caracteres")
    private String nome;

    private BigDecimal preco;
    private int quantidade;
    private UUID fornecedorId;
}