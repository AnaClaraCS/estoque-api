package com.projeto.estoque.domain.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import com.projeto.estoque.application.services.FornecedorService;
import com.projeto.estoque.domain.entities.Fornecedor;
import com.projeto.estoque.application.exceptions.FornecedorDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.FornecedorNaoEncontradoException;
import com.projeto.estoque.domain.util.CriarFakerFonecedor;
import com.projeto.estoque.infrastructure.repository.FornecedorRepository;

public class FornecedorServiceTest {

    @Mock
    private FornecedorRepository fornecedorRepository;

    @BeforeEach
    public void setUp() {
        fornecedorRepository = mock(FornecedorRepository.class);
    }
    
    @Test
    @DisplayName("Deve criar um fornecedor com sucesso ")
    public void criarFornecedorComSucesso(){
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
        request.setNome(null);

        var fornecedorService = new FornecedorService(fornecedorRepository);
        assertThrows(FornecedorDeveTerNomeValidoException.class, () -> {
            fornecedorService.criar(request);
        });
    }

    @Test
    @DisplayName("Deve atualizar um fornecedor com sucesso")
    public void atualizarFornecedorComSucesso(){
        var fornecedorExistente = CriarFakerFonecedor.criarFornecedor();
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
        var fornecedorExistente = CriarFakerFonecedor.criarFornecedor();
        var request = CriarFakerFonecedor.criarFornecedorDtoIn();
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
        var fornecedorExistente = CriarFakerFonecedor.criarFornecedor();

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
        var fornecedorExistente = CriarFakerFonecedor.criarFornecedor();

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

    @Test
    @DisplayName("Deve consultar fornecedors com paginação")
    public void consultarFornecedoresComPaginacao() {
        // Arrange
        //Criando paginação
        int page = 0, size = 2;
        String direction = "asc";
        var pageable = PageRequest.of(page, size, Sort.by("nome").ascending());
        //Criando fornecedores
        var fornecedor1 = CriarFakerFonecedor.criarFornecedor();
        fornecedor1.setNome("Alfa Distribuidora de Materiais Elétrico");
        var fornecedor2 = CriarFakerFonecedor.criarFornecedor();
        fornecedor2.setNome("Beta Produtos Químicos Ltda");

        var fornecedorsPage = new PageImpl<>(List.of(fornecedor1, fornecedor2), pageable, 2);

        when(fornecedorRepository.findAll(pageable)).thenReturn(fornecedorsPage);
        
        var fornecedorService = new FornecedorService(fornecedorRepository);
        var result = fornecedorService.consultar(page, size, direction);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());
        assertEquals("Alfa Distribuidora de Materiais Elétrico", result.getContent().get(0).getNome());
        assertEquals("Beta Produtos Químicos Ltda", result.getContent().get(1).getNome());
        verify(fornecedorRepository).findAll(pageable);
    }
}
