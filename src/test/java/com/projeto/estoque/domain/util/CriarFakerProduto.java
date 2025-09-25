package com.projeto.estoque.domain.util;

import java.util.UUID;

import com.github.javafaker.Faker;
import com.projeto.domain.dtos.ProdutoDtoIn;
import com.projeto.domain.entities.Produto;

public class CriarFakerProduto {

    private final static Faker faker = new Faker();

    public static Produto criarProduto(){
        var produto = new Produto();
        produto.setNome(faker.commerce().productName());
        produto.setFornecedor(CriarFakerFonecedor.criarFornecedor());
        produto.setQuantidade(faker.number().numberBetween(1, 100));
        produto.setPreco(faker.number().randomDouble(2, 10, 500));
        return produto;
    }

    public static ProdutoDtoIn criarFakerProdutoDtoIn(){
        var produtoDtoIn = new ProdutoDtoIn();
        produtoDtoIn.setNome(faker.commerce().productName());
        produtoDtoIn.setFornecedorId(UUID.randomUUID());
        produtoDtoIn.setQuantidade(faker.number().numberBetween(1, 100));
        produtoDtoIn.setPreco(faker.number().randomDouble(2, 10, 500));
        return produtoDtoIn;
    }
    
}
