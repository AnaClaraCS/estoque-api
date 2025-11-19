package com.projeto.estoque.application.exceptions;

import java.util.UUID;

public class ProdutoNaoEncontradoException extends RuntimeException {

    private UUID id;
    public ProdutoNaoEncontradoException(UUID id) {
        this.id = id;
    }

    @Override
    public String getMessage() {
        return "Produto não encontrado para o ID: " + id.toString();
    }
    
}
