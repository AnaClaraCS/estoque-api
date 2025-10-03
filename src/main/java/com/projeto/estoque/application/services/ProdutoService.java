package com.projeto.estoque.application.services;

import java.time.LocalDate;
import java.util.UUID;

import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;
import com.projeto.estoque.domain.entities.Fornecedor;
import com.projeto.estoque.domain.entities.Produto;
import com.projeto.estoque.application.exceptions.ProdutoDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.ProdutoNaoEncontradoException;
import com.projeto.estoque.infrastructure.components.RabbitMQProducer;
import com.projeto.estoque.infrastructure.events.ProdutoLog;
import com.projeto.estoque.infrastructure.repository.ProdutoRepository;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class ProdutoService implements IProdutoService {

    private final ProdutoRepository produtoRepository;
    private final FornecedorService fornecedorService;
    private final RabbitMQProducer rabbitMQProducer;

    public ProdutoService(
        ProdutoRepository produtoRepository, 
        FornecedorService fornecedorService,
        RabbitMQProducer rabbitMQProducer) {
        this.produtoRepository = produtoRepository;
        this.fornecedorService = fornecedorService;
        this.rabbitMQProducer = rabbitMQProducer;
    }

    @Override
    public ProdutoDtoOut criar(ProdutoDtoIn produtoIn) {
        if(produtoIn.getNome() == null || produtoIn.getNome().isBlank()) {
            throw new ProdutoDeveTerNomeValidoException();
        }
        var mapper = new ModelMapper();

        var fornecedorOut = fornecedorService.buscar(produtoIn.getFornecedorId());
        Fornecedor fornecedor = mapper.map(fornecedorOut, Fornecedor.class);

        var produto = mapper.map(produtoIn, Produto.class);
        produto.setFornecedor(fornecedor);
        produto = produtoRepository.save(produto);
        var produtoOut = mapper.map(produto, ProdutoDtoOut.class);

        var produtoLog = mapper.map(produto, ProdutoLog.class);
        produtoLog.setFornecedorNome(fornecedor.getNome());
        produtoLog.setTimestamp(LocalDate.now());
        this.rabbitMQProducer.send(produtoLog);
        
        return produtoOut;
    }

    @Override
    public ProdutoDtoOut buscar(UUID id) {
        var Produto = produtoRepository.findById(id)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        var mapper = new ModelMapper();
        var ProdutoOut = mapper.map(Produto, ProdutoDtoOut.class);
        return ProdutoOut;
    }

    @Override
    public ProdutoDtoOut atualizar(UUID id, ProdutoDtoIn produtoIn) {
        if(produtoIn.getNome() == null || produtoIn.getNome().isBlank()) {
            throw new ProdutoDeveTerNomeValidoException();
        }
        var produto = produtoRepository.findById(id)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        var mapper = new ModelMapper();
        mapper.map(produtoIn, produto);
        produto = produtoRepository.save(produto);
        var produtoOut = mapper.map(produto, ProdutoDtoOut.class);
        return produtoOut;
    }

    @Override
    public ProdutoDtoOut deletar(UUID id) {
        var Produto = produtoRepository.findById(id)
            .orElseThrow(() -> new ProdutoNaoEncontradoException(id));
        produtoRepository.delete(Produto);
        var mapper = new ModelMapper();
        var ProdutoOut = mapper.map(Produto, ProdutoDtoOut.class);
        return ProdutoOut;
    }

    @Override
    public Page<ProdutoDtoOut> consultar(int page, int size, String sortBy, String direction) {
        var sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(Sort.Order.asc(sortBy)) : 
                    Sort.by(Sort.Order.desc(sortBy));
        var pageable = PageRequest.of(page, size, sort);
        var produtos = produtoRepository.findAll(pageable);
        var mapper = new ModelMapper();
        return produtos.map(produto -> mapper.map(produto, ProdutoDtoOut.class));
    }
    
}
