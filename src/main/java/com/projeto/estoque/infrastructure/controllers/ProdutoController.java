package com.projeto.estoque.infrastructure.controllers;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.projeto.estoque.application.dtos.ProdutoDtoIn;
import com.projeto.estoque.application.dtos.ProdutoDtoOut;
import com.projeto.estoque.application.services.ProdutoService;

import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/estoque/produtos")
@Tag(name = "Produtos", description = "Endpoints para gerenciamento de Produtos.")
public class ProdutoController {

	@Autowired ProdutoService produtoService;

	@PostMapping
	@Operation(summary = "Criar um Produto", description = "Endpoint para criar um novo Produto.")
	public ResponseEntity<ProdutoDtoOut> post(@RequestBody @Valid ProdutoDtoIn request) {
		return ResponseEntity.ok(produtoService.criar(request));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Atualizar um Produto", description = "Endpoint para atualizar um Produto existente.")
	public ResponseEntity<ProdutoDtoOut> put(@PathVariable UUID id, @RequestBody @Valid ProdutoDtoIn request) {
		return ResponseEntity.ok(produtoService.atualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Excluir um Produto", description = "Endpoint para excluir um Produto existente.")
	public ResponseEntity<ProdutoDtoOut> delete(@PathVariable UUID id) {
		return ResponseEntity.ok(produtoService.deletar(id));
	}

	@GetMapping
	@Operation(summary = "Obter Produtos", description = "Endpoint para obter os Produtos.")
	public ResponseEntity<Page<ProdutoDtoOut>> get(
		@RequestParam(defaultValue = "0") int pagina,
		@RequestParam(defaultValue = "25") int qtdRegistros,
		@RequestParam(defaultValue = "nome") String campoOrdenacao,
		@RequestParam(defaultValue = "asc") String tipoOrdenacao,
		@RequestParam(required = false) UUID fornecedorId
	){
		return ResponseEntity.ok(produtoService.consultar(pagina, qtdRegistros, campoOrdenacao, tipoOrdenacao, fornecedorId));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obter Produto por ID", description = "Endpoint para obter um Produto pelo ID.")
	public ResponseEntity<ProdutoDtoOut> getById(@PathVariable UUID id) {
		return ResponseEntity.ok(produtoService.buscar(id));
	}

}
