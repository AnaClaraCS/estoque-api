package com.projeto.estoque.domain.controllers;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;
import com.projeto.estoque.application.services.ProdutoService;
import com.projeto.estoque.application.exceptions.ProdutoNaoEncontradoException;
import com.projeto.estoque.domain.util.CriarFakerProduto;
import com.projeto.estoque.infrastructure.controllers.ProdutoController;

@WebMvcTest(ProdutoController.class)
public class ProdutoControllerTest {

    private final String BASE_URL = "/api/estoque/produtos";

    @Autowired
    private MockMvc mockMvc;
    
    @SuppressWarnings("deprecated")
    @MockBean
    private ProdutoService produtoService;

    @Test
    @DisplayName("Deve criar um produto e retornar status 200")
    public void criarProdutoComSucesso() throws Exception {
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(request, ProdutoDtoOut.class);
        response.setId(UUID.randomUUID());

        when(produtoService.criar(any(ProdutoDtoIn.class))).thenReturn(response);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mockMvc.perform(post(BASE_URL)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(response.getId().toString()))
            .andExpect(jsonPath("$.nome").value(request.getNome()));
    }

    @Test
    @DisplayName("Deve retornar bad request ao tentar criar um produto com nome nulo")
    public void naoDeveCriarProdutoComNomeNulo() throws Exception {
        var request = CriarFakerProduto.criarProdutoDtoIn();
        request.setNome(null);

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mockMvc.perform(post(BASE_URL)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.nome").value("Nome é obrigatório"));
    }

    @Test
    @DisplayName("Deve atualizar um produto e retornar status 200")
    public void atualizarProdutoComSucesso() throws Exception {
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(request, ProdutoDtoOut.class);
        var id = UUID.randomUUID();
        response.setId(id);

        when(produtoService.atualizar(any(UUID.class), any(ProdutoDtoIn.class)))
            .thenReturn(response);
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mockMvc.perform(put(BASE_URL + "/" + id)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(response.getId().toString()))
            .andExpect(jsonPath("$.nome").value(request.getNome()));
    }

    @Test
    @DisplayName("Deve retornar bad request ao tentar atualizar um produto com nome nulo")
    public void naoDeveAtualizarProdutoComNomeNulo() throws Exception {
        var request = CriarFakerProduto.criarProdutoDtoIn();
        request.setNome(null);
        var id = UUID.randomUUID();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        mockMvc.perform(put(BASE_URL + "/" + id)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.nome").value("Nome é obrigatório"));
    }

    @Test
    @DisplayName("Deve retornar not found ao tentar atualizar um produto inexistente")
    public void naoDeveAtualizarProdutoInexistente() throws Exception {
        var request = CriarFakerProduto.criarProdutoDtoIn();
        var idInexistente = UUID.randomUUID();

        when(produtoService.atualizar(any(UUID.class), any(ProdutoDtoIn.class)))
            .thenThrow(new ProdutoNaoEncontradoException(idInexistente));

        ObjectMapper objectMapper = new ObjectMapper();
        mockMvc.perform(put(BASE_URL + "/" + idInexistente)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve buscar um produto por ID e retornar status 200")
    public void buscarProdutoPorIdComSucesso() throws Exception {
        var produto = CriarFakerProduto.criarProduto();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(produto, ProdutoDtoOut.class);

        when(produtoService.buscar(produto.getId())).thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/" + produto.getId())
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(response.getId().toString()))
            .andExpect(jsonPath("$.nome").value(response.getNome()));
    }

    @Test
    @DisplayName("Deve retornar not found ao buscar um produto inexistente")
    public void naoDeveBuscarProdutoInexistente() throws Exception {
        var idInexistente = UUID.randomUUID();

        when(produtoService.buscar(idInexistente))
            .thenThrow(new ProdutoNaoEncontradoException(idInexistente));

        mockMvc.perform(get(BASE_URL + "/" + idInexistente)
                .contentType("application/json"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve excluir um produto e retornar status 200")
    public void excluirProdutoComSucesso() throws Exception {
        var produto = CriarFakerProduto.criarProduto();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(produto, ProdutoDtoOut.class);

        when(produtoService.deletar(produto.getId())).thenReturn(response);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .delete(BASE_URL + "/" + produto.getId())
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(produto.getId().toString()))
            .andExpect(jsonPath("$.nome").value(produto.getNome()));
    }

    @Test
    @DisplayName("Deve retornar not found ao tentar excluir um produto inexistente")
    public void naoDeveExcluirProdutoInexistente() throws Exception {
        var idInexistente = UUID.randomUUID();

        when(produtoService.deletar(idInexistente))
            .thenThrow(new ProdutoNaoEncontradoException(idInexistente));

        mockMvc.perform(delete(BASE_URL + "/" + idInexistente)
                .contentType("application/json"))
            .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("Deve listar produtos e retornar status 200")
    public void listarProdutosComSucesso() throws Exception {
        var produto1 = CriarFakerProduto.criarProdutoDtoOut();
        produto1.setNome("Alpha Supplies");
        var produto2 = CriarFakerProduto.criarProdutoDtoOut();
        produto2.setNome("Beta Traders");
        var page = new org.springframework.data.domain.PageImpl<ProdutoDtoOut>(java.util.List.of(produto1, produto2));

        when(produtoService.consultar(0, 25,"nome", "asc", null)).thenReturn(page);

        mockMvc.perform(get(BASE_URL)
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(produto1.getId().toString()))
            .andExpect(jsonPath("$.content[0].nome").value(produto1.getNome()))
            .andExpect(jsonPath("$.content[1].id").value(produto2.getId().toString()))
            .andExpect(jsonPath("$.content[1].nome").value(produto2.getNome()));
    }

}
