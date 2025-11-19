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
import com.projeto.estoque.application.dtos.FornecedorDtoIn;
import com.projeto.estoque.application.dtos.FornecedorDtoOut;
import com.projeto.estoque.application.services.FornecedorService;
import com.projeto.estoque.application.exceptions.FornecedorNaoEncontradoException;
import com.projeto.estoque.domain.util.CriarFakerFonecedor;
import com.projeto.estoque.infrastructure.controllers.FornecedorController;

@WebMvcTest(FornecedorController.class)
public class FornecedorControllerTest {

    private final String BASE_URL = "/api/estoque/fornecedores";

    @Autowired
    private MockMvc mockMvc;
    
    @SuppressWarnings("deprecated")
    @MockBean
    private FornecedorService fornecedorService;

    @Test
    @DisplayName("Deve criar um fornecedor e retornar status 200")
    public void criarFornecedorComSucesso() throws Exception {
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(request, FornecedorDtoOut.class);
        response.setId(UUID.randomUUID());

        when(fornecedorService.criar(any(FornecedorDtoIn.class))).thenReturn(response);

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
    @DisplayName("Deve retornar bad request ao tentar criar um fornecedor com nome nulo")
    public void naoDeveCriarFornecedorComNomeNulo() throws Exception {
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
    @DisplayName("Deve atualizar um fornecedor e retornar status 200")
    public void atualizarFornecedorComSucesso() throws Exception {
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(request, FornecedorDtoOut.class);
        var id = UUID.randomUUID();
        response.setId(id);

        when(fornecedorService.atualizar(any(UUID.class), any(FornecedorDtoIn.class)))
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
    @DisplayName("Deve retornar bad request ao tentar atualizar um fornecedor com nome nulo")
    public void naoDeveAtualizarFornecedorComNomeNulo() throws Exception {
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
    @DisplayName("Deve retornar not found ao tentar atualizar um fornecedor inexistente")
    public void naoDeveAtualizarFornecedorInexistente() throws Exception {
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
        var idInexistente = UUID.randomUUID();

        when(fornecedorService.atualizar(any(UUID.class), any(FornecedorDtoIn.class)))
            .thenThrow(new FornecedorNaoEncontradoException(idInexistente));

        ObjectMapper objectMapper = new ObjectMapper();
        mockMvc.perform(put(BASE_URL + "/" + idInexistente)
                .contentType("application/json")
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve buscar um fornecedor por ID e retornar status 200")
    public void buscarFornecedorPorIdComSucesso() throws Exception {
        var fornecedor = CriarFakerFonecedor.criarFornecedor();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(fornecedor, FornecedorDtoOut.class);

        when(fornecedorService.buscar(fornecedor.getId())).thenReturn(response);

        mockMvc.perform(get(BASE_URL + "/" + fornecedor.getId())
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(response.getId().toString()))
            .andExpect(jsonPath("$.nome").value(response.getNome()));
    }

    @Test
    @DisplayName("Deve retornar not found ao buscar um fornecedor inexistente")
    public void naoDeveBuscarFornecedorInexistente() throws Exception {
        var idInexistente = UUID.randomUUID();

        when(fornecedorService.buscar(idInexistente))
            .thenThrow(new FornecedorNaoEncontradoException(idInexistente));

        mockMvc.perform(get(BASE_URL + "/" + idInexistente)
                .contentType("application/json"))
            .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve excluir um fornecedor e retornar status 200")
    public void excluirFornecedorComSucesso() throws Exception {
        var fornecedor = CriarFakerFonecedor.criarFornecedor();
        var modelmapper = new ModelMapper();
        var response = modelmapper.map(fornecedor, FornecedorDtoOut.class);

        when(fornecedorService.deletar(fornecedor.getId())).thenReturn(response);

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .delete(BASE_URL + "/" + fornecedor.getId())
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(fornecedor.getId().toString()))
            .andExpect(jsonPath("$.nome").value(fornecedor.getNome()));
    }

    @Test
    @DisplayName("Deve retornar not found ao tentar excluir um fornecedor inexistente")
    public void naoDeveExcluirFornecedorInexistente() throws Exception {
        var idInexistente = UUID.randomUUID();

        when(fornecedorService.deletar(idInexistente))
            .thenThrow(new FornecedorNaoEncontradoException(idInexistente));

        mockMvc.perform(delete(BASE_URL + "/" + idInexistente)
                .contentType("application/json"))
            .andExpect(status().isNotFound());
    }
    
    @Test
    @DisplayName("Deve listar fornecedores e retornar status 200")
    public void listarFornecedoresComSucesso() throws Exception {
        var fornecedor1 = CriarFakerFonecedor.criarFornecedorDtoOut();
        fornecedor1.setNome("Alpha Supplies");
        var fornecedor2 = CriarFakerFonecedor.criarFornecedorDtoOut();
        fornecedor2.setNome("Beta Traders");
        var page = new org.springframework.data.domain.PageImpl<FornecedorDtoOut>(java.util.List.of(fornecedor1, fornecedor2));

        when(fornecedorService.consultar(0, 25, "asc")).thenReturn(page);

        mockMvc.perform(get(BASE_URL)
                .contentType("application/json"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(fornecedor1.getId().toString()))
            .andExpect(jsonPath("$.content[0].nome").value(fornecedor1.getNome()))
            .andExpect(jsonPath("$.content[1].id").value(fornecedor2.getId().toString()))
            .andExpect(jsonPath("$.content[1].nome").value(fornecedor2.getNome()));
    }

}
