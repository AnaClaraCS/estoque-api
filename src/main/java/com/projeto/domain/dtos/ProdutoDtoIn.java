package com.projeto.domain.dtos;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ProdutoDtoIn {

    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 8, max = 100, message = "Nome deve ter entre 8 e 100 caracteres")
    private String nome;

    @Size(min = 8, max = 100, message = "Nome deve ter entre 8 e 100 caracteres")
    private String descricao;

    private double preco;
    private int quantidadeEstoque;
    private UUID fornecedorId;
}