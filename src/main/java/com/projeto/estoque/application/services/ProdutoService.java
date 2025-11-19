package com.projeto.estoque.application.services;

import java.time.LocalDate;
import java.util.UUID;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;
import com.projeto.estoque.application.exceptions.FornecedorNaoEncontradoException;
import com.projeto.estoque.application.exceptions.ProdutoDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.ProdutoNaoEncontradoException;
import com.projeto.estoque.domain.entities.Fornecedor;
import com.projeto.estoque.domain.entities.Produto;
import com.projeto.estoque.infrastructure.components.RabbitMQProducer;
import com.projeto.estoque.infrastructure.events.ProdutoLog;
import com.projeto.estoque.infrastructure.repository.FornecedorRepository;
import com.projeto.estoque.infrastructure.repository.ProdutoRepository;

import jakarta.transaction.Transactional;

@Service
public class ProdutoService implements IProdutoService {

    private final ProdutoRepository produtoRepository;
    private final FornecedorRepository fornecedorRepository;
    private final RabbitMQProducer rabbitMQProducer;

    public ProdutoService(
        ProdutoRepository produtoRepository, 
        FornecedorRepository fornecedorRepository,
        RabbitMQProducer rabbitMQProducer) {
        this.produtoRepository = produtoRepository;
        this.fornecedorRepository = fornecedorRepository;
        this.rabbitMQProducer = rabbitMQProducer;
    }

    @Override
    @Transactional
    public ProdutoDtoOut criar(ProdutoDtoIn produtoIn) {
        if(produtoIn.getNome() == null || produtoIn.getNome().isBlank()) {
            throw new ProdutoDeveTerNomeValidoException();
        }
        var mapper = new ModelMapper();

        Fornecedor fornecedor = fornecedorRepository.findById(produtoIn.getFornecedorId())
            .orElseThrow(() -> new FornecedorNaoEncontradoException(produtoIn.getFornecedorId()));

        var produto = mapper.map(produtoIn, Produto.class);
        produto.setFornecedor(fornecedor);
        produto.setId(null);
        produto = produtoRepository.save(produto);
        var produtoOut = mapper.map(produto, ProdutoDtoOut.class);

        var produtoLog = mapper.map(produto, ProdutoLog.class);
        produtoLog.setFornecedorNome(fornecedor.getNome());
        produtoLog.setTimestamp(LocalDate.now());
        this.rabbitMQProducer.send(produtoLog);
        System.out.println("\n\n\n\n\n\n\n\n\nProduto criado e mensagem enviada para a fila RabbitMQ.\n\n\n\n\n\n\n\n\n");
        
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
        mapper.typeMap(ProdutoDtoIn.class, Produto.class)
          .addMappings(m -> m.skip(Produto::setId));
        mapper.map(produtoIn, produto);
        produto.setId(id);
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
    public Page<ProdutoDtoOut> consultar(int page, int size, String sortBy, String direction, UUID fornecedorId) {
        var sort = direction.equalsIgnoreCase("asc") ? 
                    Sort.by(Sort.Order.asc(sortBy)) : 
                    Sort.by(Sort.Order.desc(sortBy));
        var pageable = PageRequest.of(page, size, sort);

        Page<Produto> produtos;
        if (fornecedorId != null) {
            produtos = produtoRepository.findByFornecedorId(fornecedorId, pageable);
        } else {
            produtos = produtoRepository.findAll(pageable);
        }
        
        var mapper = new ModelMapper();
        return produtos.map(produto -> mapper.map(produto, ProdutoDtoOut.class));
    }
    
}
