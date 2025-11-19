package com.projeto.estoque.application.dtos;

import java.util.UUID;

import lombok.Data;

@Data
public class FornecedorDtoOut {
    private UUID id;
    private String nome;
}