package com.projeto.estoque.application.handler;

import java.util.HashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.projeto.estoque.application.exceptions.FornecedorDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.FornecedorNaoEncontradoException;
import com.projeto.estoque.application.exceptions.ProdutoDeveTerNomeValidoException;
import com.projeto.estoque.application.exceptions.ProdutoNaoEncontradoException;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> handleGenericException(Exception ex) {
        return ResponseEntity
            .status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body("Ocorreu um erro inesperado: " + ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Object> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        // Percorre os erros de campo e adiciona ao map
        ex.getBindingResult().getAllErrors().forEach(error -> {
        String field = ((FieldError) error).getField();
            String message = error.getDefaultMessage();
            errors.put(field, message);
        });
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST) //HTTP 400
            .body(errors);
    }

    @ExceptionHandler(FornecedorNaoEncontradoException.class)
    public ResponseEntity<Object> handleFornecedorNaoEncontradoException (FornecedorNaoEncontradoException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND) //HTTP 404
            .body(ex.getMessage());
    }

    @ExceptionHandler(FornecedorDeveTerNomeValidoException.class)
    public ResponseEntity<Object> handleFornecedorDeveTerNomeValidoException (FornecedorDeveTerNomeValidoException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST) //HTTP 400
            .body(ex.getMessage());
    }

    @ExceptionHandler(ProdutoNaoEncontradoException.class)
    public ResponseEntity<Object> handleProdutoNaoEncontradoException (ProdutoNaoEncontradoException ex) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND) //HTTP 404
            .body(ex.getMessage());
    }

    @ExceptionHandler(ProdutoDeveTerNomeValidoException.class)
    public ResponseEntity<Object> handleProdutoDeveTerNomeValidoException (ProdutoDeveTerNomeValidoException ex) {
        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST) //HTTP 400
            .body(ex.getMessage());
    }


    
    
}
