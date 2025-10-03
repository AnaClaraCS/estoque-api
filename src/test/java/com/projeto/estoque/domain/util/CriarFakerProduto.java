package com.projeto.estoque.domain.util;

import java.math.BigDecimal;
import java.util.UUID;

import com.github.javafaker.Faker;
import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;
import com.projeto.estoque.domain.entities.Produto;

public class CriarFakerProduto {

    private final static Faker faker = new Faker();

    public static Produto criarProduto(){
        var produto = new Produto();
        produto.setNome(faker.commerce().productName());
        produto.setFornecedor(CriarFakerFonecedor.criarFornecedor());
        produto.setQuantidade(faker.number().numberBetween(1, 100));
        produto.setPreco(BigDecimal.valueOf(faker.number().randomDouble(2, 10, 500)));
        produto.setId(UUID.randomUUID());
        return produto;
    }

    public static ProdutoDtoIn criarProdutoDtoIn(){
        var produtoDtoIn = new ProdutoDtoIn();
        produtoDtoIn.setNome(faker.commerce().productName());
        produtoDtoIn.setFornecedorId(UUID.randomUUID());
        produtoDtoIn.setQuantidade(faker.number().numberBetween(1, 100));
        produtoDtoIn.setPreco(BigDecimal.valueOf(faker.number().randomDouble(2, 10, 500)));
        return produtoDtoIn;
    }

    public static ProdutoDtoOut criarProdutoDtoOut(){
        var produtoDtoOut = new ProdutoDtoOut();
        produtoDtoOut.setNome(faker.commerce().productName());
        produtoDtoOut.setFornecedorId(UUID.randomUUID());
        produtoDtoOut.setQuantidade(faker.number().numberBetween(1, 100));
        produtoDtoOut.setPreco(BigDecimal.valueOf(faker.number().randomDouble(2, 10, 500)));
        produtoDtoOut.setId(UUID.randomUUID());
        return produtoDtoOut;
    }
}
