package com.projeto.estoque.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;


import com.projeto.estoque.application.services.ProdutoService;
import com.projeto.estoque.domain.entities.Fornecedor;
import com.projeto.estoque.domain.entities.Produto;
import com.projeto.estoque.application.exceptions.ProdutoDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.ProdutoNaoEncontradoException;
import com.projeto.estoque.domain.util.CriarFakerFonecedor;
import com.projeto.estoque.domain.util.CriarFakerProduto;
import com.projeto.estoque.infrastructure.components.RabbitMQProducer;
import com.projeto.estoque.infrastructure.repository.FornecedorRepository;
import com.projeto.estoque.infrastructure.repository.ProdutoRepository;

public class ProdutoServiceTest {

    private ProdutoRepository produtoRepository;
    private FornecedorRepository fornecedorRepository;
    private RabbitMQProducer rabbitMQProducer;

    @BeforeEach
    public void setUp() {
        produtoRepository = mock(ProdutoRepository.class);
        fornecedorRepository = mock(FornecedorRepository.class);
        rabbitMQProducer = mock(RabbitMQProducer.class);
    }
    
    @Test
    @DisplayName("Deve criar um produto com sucesso ")
    public void criarProdutoComSucesso(){
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var mapper = new ModelMapper();
        var fornecedorOut = CriarFakerFonecedor.criarFornecedorDtoOut();
        request.setFornecedorId(fornecedorOut.getId());
        var produto = mapper.map(request, Produto.class);
        produto.setId(UUID.randomUUID());

        var fornecedorEntity = mapper.map(fornecedorOut, Fornecedor.class);
        when(fornecedorRepository.findById(request.getFornecedorId()))
            .thenReturn(Optional.of(fornecedorEntity));

        when(produtoRepository.save(any(Produto.class)))
            .thenReturn(produto);

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        var response = produtoService.criar(request);

        assert response != null;
        assert response.getId() != null;
        assert response.getNome().equals(request.getNome());
        assertEquals(request.getFornecedorId(), response.getFornecedorId());
        assertEquals(request.getQuantidade(), response.getQuantidade());
        assertEquals(request.getPreco(), response.getPreco());
    }

    @Test
    @DisplayName("Não deve criar um produto quando o nome for nulo")
    public void naoDeveCriarProdutoQuandoNomeForNulo(){
        var request = CriarFakerProduto.criarProdutoDtoIn();
        request.setNome(null);

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        assertThrows(ProdutoDeveTerNomeValidoException.class, () -> {
            produtoService.criar(request);
        });
    }

    @Test
    @DisplayName("Deve atualizar um produto com sucesso")
    public void atualizarProdutoComSucesso(){
        var produtoExistente = CriarFakerProduto.criarProduto();
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var produtoAtualizado = produtoExistente;
        produtoAtualizado.setNome(request.getNome());

        when(produtoRepository.findById(produtoExistente.getId()))
            .thenReturn(java.util.Optional.of(produtoExistente));
        
        when(produtoRepository.save(any(Produto.class)))
            .thenReturn(produtoAtualizado);

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        var response = produtoService.atualizar(produtoExistente.getId(), request);

        assert response != null;
        assert response.getId().equals(produtoExistente.getId());
        assert response.getNome().equals(request.getNome());
        assertEquals(request.getFornecedorId(), response.getFornecedorId());
        assertEquals(request.getQuantidade(), response.getQuantidade());
        assertEquals(request.getPreco(), response.getPreco());
    }

    @Test
    @DisplayName("Não deve atualizar um produto inexistente")
    public void naoDeveAtualizarProdutoInexistente(){
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var idInexistente = UUID.randomUUID();

        when(produtoRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            produtoService.atualizar(idInexistente, request);
        });
    }

    @Test
    @DisplayName("Não deve atualizar um produto quando o nome for nulo")
    public void naoDeveAtualizarProdutoQuandoNomeForNulo(){
        var produtoExistente = CriarFakerProduto.criarProduto();
        var request = CriarFakerProduto.criarProdutoDtoIn();
        request.setNome(null);

        when(produtoRepository.findById(produtoExistente.getId()))
            .thenReturn(java.util.Optional.of(produtoExistente));

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        
        assertThrows(ProdutoDeveTerNomeValidoException.class, () -> {
            produtoService.atualizar(produtoExistente.getId(), request);
        });
    }

    @Test
    @DisplayName("Deve buscar um produto com sucesso")
    public void buscarProdutoComSucesso(){
        var produtoExistente = CriarFakerProduto.criarProduto();

        when(produtoRepository.findById(produtoExistente.getId()))
            .thenReturn(java.util.Optional.of(produtoExistente));

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        var response = produtoService.buscar(produtoExistente.getId());

        assert response != null;
        assert response.getId().equals(produtoExistente.getId());
        assert response.getNome().equals(produtoExistente.getNome());
        assertEquals(produtoExistente.getFornecedor().getId(), response.getFornecedorId());
        assertEquals(produtoExistente.getQuantidade(), response.getQuantidade());
        assertEquals(produtoExistente.getPreco(), response.getPreco());
    }

    @Test
    @DisplayName("Não deve buscar um produto inexistente")
    public void naoDeveBuscarProdutoInexistente(){
        var idInexistente = UUID.randomUUID();

        when(produtoRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            produtoService.buscar(idInexistente);
        });
    }

    @Test
    @DisplayName("Deve deletar um produto com sucesso")
    public void deletarProdutoComSucesso(){
        var produtoExistente = CriarFakerProduto.criarProduto();

        when(produtoRepository.findById(produtoExistente.getId()))
            .thenReturn(java.util.Optional.of(produtoExistente));

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        var response = produtoService.deletar(produtoExistente.getId());

        assert response != null;
        assert response.getId().equals(produtoExistente.getId());
        assert response.getNome().equals(produtoExistente.getNome());
        verify(produtoRepository).delete(produtoExistente);
        assertEquals(produtoExistente.getFornecedor().getId(), response.getFornecedorId());
        assertEquals(produtoExistente.getQuantidade(), response.getQuantidade());
        assertEquals(produtoExistente.getPreco(), response.getPreco());
    }

    @Test
    @DisplayName("Não deve deletar um produto inexistente")
    public void naoDeveDeletarProdutoInexistente(){
        var idInexistente = UUID.randomUUID();

        when(produtoRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        
        assertThrows(ProdutoNaoEncontradoException.class, () -> {
            produtoService.deletar(idInexistente);
        });
    }

    @Test
    @DisplayName("Deve consultar produtos com paginação")
    public void consultarProdutosComPaginacao() {
        // Arrange
        //Criando paginação
        int page = 0, size = 2;
        String direction = "asc", sortBy = "nome";
        var pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
        //Criando produtos
        var produto1 = CriarFakerProduto.criarProduto();
        produto1.setNome("Alfa");
        var produto2 = CriarFakerProduto.criarProduto();
        produto2.setNome("Beta");

        var produtosPage = new PageImpl<>(List.of(produto1, produto2), pageable, 2);

        when(produtoRepository.findAll(pageable)).thenReturn(produtosPage);
        
        var produtoService = new ProdutoService(produtoRepository, fornecedorRepository, rabbitMQProducer);
        var result = produtoService.consultar(page, size, sortBy, direction, null);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Alfa", result.getContent().get(0).getNome());
        assertEquals("Beta", result.getContent().get(1).getNome());
        verify(produtoRepository).findAll(pageable);
    }
}
