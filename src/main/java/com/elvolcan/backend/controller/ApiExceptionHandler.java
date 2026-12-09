package com.elvolcan.backend.controller;

import com.elvolcan.backend.exception.AccesoDenegadoException;
import com.elvolcan.backend.exception.ConflictoException;
import com.elvolcan.backend.exception.NegocioException;
import com.elvolcan.backend.exception.NoAutenticadoException;
import com.elvolcan.backend.exception.RecursoNoEncontradoException;
import com.elvolcan.backend.exception.ReglaNegocioException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> solicitudInvalida(MethodArgumentNotValidException ex) {
        List<Map<String, String>> detalles = ex.getBindingResult().getFieldErrors().stream()
                .sorted(Comparator.comparing(FieldError::getField))
                .map(error -> Map.of(
                        "campo", error.getField(),
                        "mensaje", Objects.requireNonNullElse(error.getDefaultMessage(), "Valor inválido")))
                .collect(Collectors.toList());

        String mensaje = detalles.size() == 1
                ? detalles.get(0).get("mensaje")
                : "Revisa los campos indicados y vuelve a intentarlo";

        return ResponseEntity.badRequest().body(Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "error", mensaje,
                "detalles", detalles));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> cuerpoSolicitudInvalido(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "status", HttpStatus.BAD_REQUEST.value(),
                "error", "El cuerpo de la solicitud no tiene un formato válido"));
    }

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
