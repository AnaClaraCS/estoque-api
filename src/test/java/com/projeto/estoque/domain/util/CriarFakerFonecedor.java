package com.projeto.estoque.domain.util;

import java.util.UUID;

import com.github.javafaker.Faker;
import com.projeto.domain.dtos.FornecedorDtoIn;
import com.projeto.domain.dtos.FornecedorDtoOut;
import com.projeto.domain.entities.Fornecedor;

public class CriarFakerFonecedor {

    private final static Faker faker = new Faker();

    public static Fornecedor criarFonercedor(){
        Fornecedor fornecedor = new Fornecedor();
        fornecedor.setNome(faker.company().name());
        fornecedor.setId(UUID.randomUUID());
        return fornecedor;
    }

    public static FornecedorDtoIn criarFakerFornecedorDtoIn(){
        FornecedorDtoIn fornecedorDtoIn = new FornecedorDtoIn();
        fornecedorDtoIn.setNome(faker.company().name());
        return fornecedorDtoIn;
    }

    public static FornecedorDtoOut criaFornecedorDtoOut(){
        FornecedorDtoOut fornecedorDtoOut = new FornecedorDtoOut();
        fornecedorDtoOut.setId(UUID.randomUUID());
        fornecedorDtoOut.setNome(faker.company().name());
        return fornecedorDtoOut;
    }
}
