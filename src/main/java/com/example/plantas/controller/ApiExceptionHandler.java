package com.example.plantas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.ErrorResponse;
import org.springframework.web.server.ResponseStatusException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> handleStatus(ResponseStatusException ex) {
        HttpStatus status = HttpStatus.valueOf(ex.getStatusCode().value());
        return ResponseEntity.status(status).body(Map.of(
            "message", ex.getReason() == null ? "Erro na requisição" : ex.getReason()
        ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
    }

    // Qualquer erro não previsto: registra o stack trace no console e mostra a causa real na tela
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneric(Exception ex) throws Exception {
        if (ex instanceof ErrorResponse er) {   // 404, 405, corpo inválido etc. mantêm o status certo
            return ResponseEntity.status(er.getStatusCode()).body(Map.of("message",
                er.getBody().getDetail() == null ? "Erro na requisição" : er.getBody().getDetail()));
        }
        log.error("Erro inesperado na API", ex);
        Throwable raiz = ex;
        while (raiz.getCause() != null && raiz.getCause() != raiz) raiz = raiz.getCause();
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("message",
            "Erro interno: " + raiz.getClass().getSimpleName() + ": " + raiz.getMessage()));
    }
}
