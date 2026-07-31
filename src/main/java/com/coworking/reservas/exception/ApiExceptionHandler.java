package com.coworking.reservas.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(ErroDeNegocioException.class)
    public ResponseEntity<Map<String, String>> handleErroDeNegocioException(ErroDeNegocioException excecao) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(ConflitoHorarioException.class)
    public ResponseEntity<Map<String, String>> tratarConflito(ConflitoHorarioException excecao) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, String>> tratarNaoEncontrado(RecursoNaoEncontradoException excecao) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("erro", excecao.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> tratarErroDeValidacao(MethodArgumentNotValidException excecao) {
        Map<String, String> erros = excecao.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        erro -> erro.getDefaultMessage() != null ? erro.getDefaultMessage() : "Valor invalido",
                        (a, b) -> a
                ));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(erros);
    }
}