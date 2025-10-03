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

import com.projeto.estoque.application.dtos.FornecedorDtoIn;
import com.projeto.estoque.application.dtos.FornecedorDtoOut;
import com.projeto.estoque.application.services.FornecedorService;

import org.springframework.web.bind.annotation.RequestBody;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/estoque/fornecedores")
@Tag(name = "Fornecedores", description = "Endpoints para gerenciamento de Fornecedores.")
public class FornecedorController {

	@Autowired FornecedorService fornecedorService;

	@PostMapping
	@Operation(summary = "Criar um Fornecedor", description = "Endpoint para criar um novo Fornecedor.")
	public ResponseEntity<FornecedorDtoOut> post(@RequestBody @Valid FornecedorDtoIn request) {
		return ResponseEntity.ok(fornecedorService.criar(request));
	}

	@PutMapping("/{id}")
	@Operation(summary = "Atualizar um Fornecedor", description = "Endpoint para atualizar um Fornecedor existente.")
	public ResponseEntity<FornecedorDtoOut> put(@PathVariable UUID id, @RequestBody @Valid FornecedorDtoIn request) {
		return ResponseEntity.ok(fornecedorService.atualizar(id, request));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Excluir um Fornecedor", description = "Endpoint para excluir um Fornecedor existente.")
	public ResponseEntity<FornecedorDtoOut> delete(@PathVariable UUID id) {
		return ResponseEntity.ok(fornecedorService.deletar(id));
	}

	@GetMapping
	@Operation(summary = "Obter Fornecedores", description = "Endpoint para obter os Fornecedores.")
	public ResponseEntity<Page<FornecedorDtoOut>> get(
		@RequestParam(defaultValue = "0") int pagina,
		@RequestParam(defaultValue = "25") int qtdRegistros,
		@RequestParam(defaultValue = "asc") String tipoOrdenacao
	){
		return ResponseEntity.ok(fornecedorService.consultar(pagina, qtdRegistros, tipoOrdenacao));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Obter Fornecedor por ID", description = "Endpoint para obter um Fornecedor pelo ID.")
	public ResponseEntity<FornecedorDtoOut> getById(@PathVariable UUID id) {
		return ResponseEntity.ok(fornecedorService.buscar(id));
	}

}
