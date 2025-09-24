package com.projeto.estoque.domain.services;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;

import com.projeto.domain.entities.Fornecedor;
import com.projeto.domain.exceptions.FornecedorDeveTerNomeValidoException;
import com.projeto.domain.exceptions.FornecedorNaoEncontradoException;
import com.projeto.domain.repository.FornecedorRepository;
import com.projeto.domain.services.FornecedorService;
import com.projeto.estoque.domain.util.CriarFakerFonecedor;

public class FornecedorServiceTest {

    private FornecedorRepository fornecedorRepository;

    public void setUp() {
        mock(FornecedorRepository.class);
    }
    
    @Test
    @DisplayName("Deve criar um fornecedor com sucesso ")
    public void criarFornecedorComSucesso(){
        var request = CriarFakerFonecedor.criarFakerFornecedorDtoIn();
        var mapper = new ModelMapper();
        var fornecedor = mapper.map(request, Fornecedor.class);
        fornecedor.setId(UUID.randomUUID());

        when(fornecedorRepository.save(any(Fornecedor.class)))
            .thenReturn(fornecedor);

        var fornecedorService = new FornecedorService(fornecedorRepository);
        var response = fornecedorService.criar(request);

        assert response != null;
        assert response.getId() != null;
        assert response.getNome().equals(request.getNome());
    }

    @Test
    @DisplayName("Não deve criar um fornecedor quando o nome for nulo")
    public void naoDeveCriarFornecedorQuandoNomeForNulo(){
        var request = CriarFakerFonecedor.criarFakerFornecedorDtoIn();
        request.setNome(null);

        var fornecedorService = new FornecedorService(fornecedorRepository);
        assertThrows(FornecedorDeveTerNomeValidoException.class, () -> {
            fornecedorService.criar(request);
        });
    }

    @Test
    @DisplayName("Deve atualizar um fornecedor com sucesso")
    public void atualizarFornecedorComSucesso(){
        var fornecedorExistente = CriarFakerFonecedor.criarFonercedor();
        var request = CriarFakerFonecedor.criarFakerFornecedorDtoIn();
        var fornecedorAtualizado = fornecedorExistente;
        fornecedorAtualizado.setNome(request.getNome());

        when(fornecedorRepository.findById(fornecedorExistente.getId()))
            .thenReturn(java.util.Optional.of(fornecedorExistente));
        
        when(fornecedorRepository.save(any(Fornecedor.class)))
            .thenReturn(fornecedorAtualizado);

        var fornecedorService = new FornecedorService(fornecedorRepository);
        var response = fornecedorService.atualizar(fornecedorExistente.getId(), request);

        assert response != null;
        assert response.getId().equals(fornecedorExistente.getId());
        assert response.getNome().equals(request.getNome());
    }

    @Test
    @DisplayName("Não deve atualizar um fornecedor inexistente")
    public void naoDeveAtualizarFornecedorInexistente(){
        var request = CriarFakerFonecedor.criarFakerFornecedorDtoIn();
        var idInexistente = UUID.randomUUID();

        when(fornecedorRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var fornecedorService = new FornecedorService(fornecedorRepository);
        
        assertThrows(FornecedorNaoEncontradoException.class, () -> {
            fornecedorService.atualizar(idInexistente, request);
        });
    }

    @Test
    @DisplayName("Não deve atualizar um fornecedor quando o nome for nulo")
    public void naoDeveAtualizarFornecedorQuandoNomeForNulo(){
        var fornecedorExistente = CriarFakerFonecedor.criarFonercedor();
        var request = CriarFakerFonecedor.criarFakerFornecedorDtoIn();
        request.setNome(null);

        when(fornecedorRepository.findById(fornecedorExistente.getId()))
            .thenReturn(java.util.Optional.of(fornecedorExistente));

        var fornecedorService = new FornecedorService(fornecedorRepository);
        
        assertThrows(FornecedorDeveTerNomeValidoException.class, () -> {
            fornecedorService.atualizar(fornecedorExistente.getId(), request);
        });
    }

    @Test
    @DisplayName("Deve buscar um fornecedor com sucesso")
    public void buscarFornecedorComSucesso(){
        var fornecedorExistente = CriarFakerFonecedor.criarFonercedor();

        when(fornecedorRepository.findById(fornecedorExistente.getId()))
            .thenReturn(java.util.Optional.of(fornecedorExistente));

        var fornecedorService = new FornecedorService(fornecedorRepository);
        var response = fornecedorService.buscar(fornecedorExistente.getId());

        assert response != null;
        assert response.getId().equals(fornecedorExistente.getId());
        assert response.getNome().equals(fornecedorExistente.getNome());
    }

    @Test
    @DisplayName("Não deve buscar um fornecedor inexistente")
    public void naoDeveBuscarFornecedorInexistente(){
        var idInexistente = UUID.randomUUID();

        when(fornecedorRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var fornecedorService = new FornecedorService(fornecedorRepository);
        
        assertThrows(FornecedorNaoEncontradoException.class, () -> {
            fornecedorService.buscar(idInexistente);
        });
    }

    @Test
    @DisplayName("Deve deletar um fornecedor com sucesso")
    public void deletarFornecedorComSucesso(){
        var fornecedorExistente = CriarFakerFonecedor.criarFonercedor();

        when(fornecedorRepository.findById(fornecedorExistente.getId()))
            .thenReturn(java.util.Optional.of(fornecedorExistente));

        var fornecedorService = new FornecedorService(fornecedorRepository);
        var response = fornecedorService.deletar(fornecedorExistente.getId());

        assert response != null;
        assert response.getId().equals(fornecedorExistente.getId());
        assert response.getNome().equals(fornecedorExistente.getNome());
        verify(fornecedorRepository).delete(fornecedorExistente);
    }

    @Test
    @DisplayName("Não deve deletar um fornecedor inexistente")
    public void naoDeveDeletarFornecedorInexistente(){
        var idInexistente = UUID.randomUUID();

        when(fornecedorRepository.findById(idInexistente))
            .thenReturn(java.util.Optional.empty());

        var fornecedorService = new FornecedorService(fornecedorRepository);
        
        assertThrows(FornecedorNaoEncontradoException.class, () -> {
            fornecedorService.deletar(idInexistente);
        });
    }

    // Faltou teste de consulta com paginação
}
