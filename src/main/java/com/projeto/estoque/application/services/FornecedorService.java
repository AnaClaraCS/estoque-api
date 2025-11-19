package com.projeto.estoque.application.services;

import java.util.UUID;

import com.projeto.estoque.application.dtos.FornecedorDtoIn;
import com.projeto.estoque.application.dtos.FornecedorDtoOut;
import com.projeto.estoque.domain.entities.Fornecedor;
import com.projeto.estoque.application.exceptions.FornecedorDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.FornecedorNaoEncontradoException;
import com.projeto.estoque.infrastructure.repository.FornecedorRepository;

import org.springframework.data.domain.Page;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class FornecedorService implements IFornecedorService {

    private final FornecedorRepository fornecedorRepository;

    public FornecedorService(FornecedorRepository fornecedorRepository) {
        this.fornecedorRepository = fornecedorRepository;
    }

    @Override
    public FornecedorDtoOut criar(FornecedorDtoIn fornecedorIn) {
        if(fornecedorIn.getNome() == null || fornecedorIn.getNome().isBlank()) {
            throw new FornecedorDeveTerNomeValidoException();
        }
        var mapper = new ModelMapper();
        var fornecedor = mapper.map(fornecedorIn, Fornecedor.class);
        fornecedor = fornecedorRepository.save(fornecedor);
        var fornecedorOut = mapper.map(fornecedor, FornecedorDtoOut.class);
        return fornecedorOut;
    }

    @Override
    public FornecedorDtoOut buscar(UUID id) {
        var fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new FornecedorNaoEncontradoException(id));
        var mapper = new ModelMapper();
        var fornecedorOut = mapper.map(fornecedor, FornecedorDtoOut.class);
        return fornecedorOut;
    }

    @Override
    public FornecedorDtoOut atualizar(UUID id, FornecedorDtoIn fornecedorIn) {
        if(fornecedorIn.getNome() == null || fornecedorIn.getNome().isBlank()) {
            throw new FornecedorDeveTerNomeValidoException();
        }
        var fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new FornecedorNaoEncontradoException(id));
        var mapper = new ModelMapper();
        mapper.map(fornecedorIn, fornecedor);
        fornecedor = fornecedorRepository.save(fornecedor);
        var fornecedorOut = mapper.map(fornecedor, FornecedorDtoOut.class);
        return fornecedorOut;
    }

    @Override
    public FornecedorDtoOut deletar(UUID id) {
        var fornecedor = fornecedorRepository.findById(id)
            .orElseThrow(() -> new FornecedorNaoEncontradoException(id));
        fornecedorRepository.delete(fornecedor);
        var mapper = new ModelMapper();
        var fornecedorOut = mapper.map(fornecedor, FornecedorDtoOut.class);
        return fornecedorOut;
    }

    @Override
    public Page<FornecedorDtoOut> consultar(int page, int size, String direction) {
        var sort = direction.equalsIgnoreCase("asc") ? 
            Sort.by(Sort.Order.asc("nome")) : 
            Sort.by(Sort.Order.desc("nome"));
        var pageable = PageRequest.of(page, size, sort);
        var fornecedores = fornecedorRepository.findAll(pageable);
        var mapper = new ModelMapper();
        return fornecedores.map(
            fornecedor -> mapper.map(fornecedor, FornecedorDtoOut.class)
        );
    }
    
}
