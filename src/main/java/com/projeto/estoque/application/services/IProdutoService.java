package com.projeto.estoque.application.services;

import java.util.UUID;

import org.springframework.data.domain.Page;

import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;

public interface IProdutoService {
    public ProdutoDtoOut criar(ProdutoDtoIn produtoIn);
    public ProdutoDtoOut buscar(UUID id);
    public ProdutoDtoOut atualizar(UUID id, ProdutoDtoIn produtoIn);
    public ProdutoDtoOut deletar(UUID id);
    public Page<ProdutoDtoOut> consultar(int page, int size, String sortBy, String direction, UUID fornecedorId);
}
