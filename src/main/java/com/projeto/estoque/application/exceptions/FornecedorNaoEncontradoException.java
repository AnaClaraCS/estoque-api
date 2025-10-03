package com.projeto.estoque.application.exceptions;

import java.util.UUID;

public class FornecedorNaoEncontradoException extends RuntimeException {

    private UUID id;
    public FornecedorNaoEncontradoException(UUID id) {
        this.id = id;
    }

    @Override
    public String getMessage() {
        return "Fornecedor não encontrado para o ID: " + id.toString();
    }
    
}