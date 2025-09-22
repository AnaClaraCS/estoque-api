package com.projeto.domain.services;

import java.util.List;
import java.util.UUID;

import com.projeto.domain.dtos.FornecedorDtoIn;
import com.projeto.domain.dtos.FornecedorDtoOut;

public interface IFornecedorService {
    public FornecedorDtoOut criar(FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut buscar(UUID id);
    public FornecedorDtoOut atualizar(UUID id, FornecedorDtoIn fornecedorIn);
    public FornecedorDtoOut deletar(UUID id);
    public List<FornecedorDtoOut> consultar(int page, int size, String direction);
}
