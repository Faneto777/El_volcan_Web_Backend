package com.elvolcan.backend.controller;

import com.elvolcan.backend.exception.AccesoDenegadoException;
import com.elvolcan.backend.exception.ConflictoException;
import com.elvolcan.backend.exception.NegocioException;
import com.elvolcan.backend.exception.NoAutenticadoException;
import com.elvolcan.backend.exception.RecursoNoEncontradoException;
import com.elvolcan.backend.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.Objects;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> recursoNoEncontrado(RecursoNoEncontradoException ex) {
        return respuesta(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, Object>> reglaNegocio(ReglaNegocioException ex) {
        return respuesta(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(ConflictoException.class)
    public ResponseEntity<Map<String, Object>> conflicto(ConflictoException ex) {
        return respuesta(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(AccesoDenegadoException.class)
    public ResponseEntity<Map<String, Object>> accesoDenegado(AccesoDenegadoException ex) {
        return respuesta(HttpStatus.FORBIDDEN, ex);
    }

    @ExceptionHandler(NoAutenticadoException.class)
    public ResponseEntity<Map<String, Object>> noAutenticado(NoAutenticadoException ex) {
        return respuesta(HttpStatus.UNAUTHORIZED, ex);
    }

    private ResponseEntity<Map<String, Object>> respuesta(HttpStatus estado, NegocioException ex) {
        return ResponseEntity.status(estado).body(Map.of(
                "status", estado.value(),
                "error", Objects.requireNonNullElse(ex.getMessage(), "Error en la solicitud")));
    }
}
