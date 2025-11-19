package com.projeto.estoque.application.services;

import java.util.UUID;

import org.springframework.data.domain.Page;

import com.projeto.estoque.application.dtos.FornecedorDtoIn;
import com.projeto.estoque.application.dtos.FornecedorDtoOut;

public interface IFornecedorService {
    public FornecedorDtoOut criar(FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut buscar(UUID id);
    public FornecedorDtoOut atualizar(UUID id, FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut deletar(UUID id);
    public Page<FornecedorDtoOut> consultar(int page, int size, String direction);
}
