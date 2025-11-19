package com.projeto.estoque.application.exceptions;

public class FornecedorDeveTerNomeValidoException extends RuntimeException {

    public FornecedorDeveTerNomeValidoException() {
    }

    @Override
    public String getMessage() {
        return "Fornecedor deve ter um nome válido, não pode ser vazio." ;
    }
    
}
