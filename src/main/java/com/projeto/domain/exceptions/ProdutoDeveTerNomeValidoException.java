package com.projeto.domain.exceptions;

public class ProdutoDeveTerNomeValidoException extends RuntimeException {

    @Override
    public String getMessage() {
        return "Fornecedor deve ter um nome válido, não pode ser vazio." ;
    }
    
}
