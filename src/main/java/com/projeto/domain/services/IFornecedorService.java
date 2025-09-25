package com.projeto.domain.services;

import java.util.UUID;

import com.projeto.domain.dtos.FornecedorDtoIn;
import com.projeto.domain.dtos.FornecedorDtoOut;

import org.springframework.data.domain.Page;

public interface IFornecedorService {
    public FornecedorDtoOut criar(FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut buscar(UUID id);
    public FornecedorDtoOut atualizar(UUID id, FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut deletar(UUID id);
    public Page<FornecedorDtoOut> consultar(int page, int size, String direction);
}
