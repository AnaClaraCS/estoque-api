package com.projeto.estoque.domain.util;

import java.util.UUID;

import com.github.javafaker.Faker;
import com.projeto.estoque.application.dtos.FornecedorDtoIn;
import com.projeto.estoque.application.dtos.FornecedorDtoOut;
import com.projeto.estoque.domain.entities.Fornecedor;

public class CriarFakerFonecedor {

    private final static Faker faker = new Faker();

    public static Fornecedor criarFornecedor(){
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(faker.company().name());
        fornecedor.setId(UUID.randomUUID());
        return fornecedor;
    }

    public static FornecedorDtoIn criarFornecedorDtoIn(){
        FornecedorDtoIn fornecedorDtoIn = new FornecedorDtoIn();
        fornecedorDtoIn.setNome(faker.company().name());
        return fornecedorDtoIn;
    }

    public static FornecedorDtoOut criarFornecedorDtoOut(){
        FornecedorDtoOut fornecedorDtoOut = new FornecedorDtoOut();
        fornecedorDtoOut.setNome(faker.company().name());
        fornecedorDtoOut.setId(UUID.randomUUID());
        return fornecedorDtoOut;
    }

}
