package com.projeto.estoque.application.dtos;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
public class FornecedorDtoIn {
    @NotBlank(message = "Nome é obrigatório")
    @Size(min = 8, max = 100, message = "Nome deve ter entre 8 e 100 caracteres")
    private String nome;
}