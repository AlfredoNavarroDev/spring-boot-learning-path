package com.alfredodev.miniproyectos4.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Un solo punto de manejo de errores para toda la API - equivalente a un
 * ExceptionFilter global en NestJS ({@literal @Catch()} + APP_FILTER).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ApiError> manejarNoEncontrado(ProductoNoEncontradoException ex) {
        // TODO (Paso 2): devolver 404 con ApiError.de(404, HttpStatus.NOT_FOUND.getReasonPhrase(), ex.getMessage())
        // Esperado: el disparador imprime "manejarNoEncontrado -> status=404 NOT_FOUND body=ApiError[...]"
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(ApiError.de(404, HttpStatus.NOT_FOUND.getReasonPhrase(), ex.getMessage()));
    }

    @ExceptionHandler(ProductoDuplicadoException.class)
    public ResponseEntity<ApiError> manejarDuplicado(ProductoDuplicadoException ex) {
        // TODO (Paso 2): devolver 409 con ApiError.de(409, HttpStatus.CONFLICT.getReasonPhrase(), ex.getMessage())
        // Esperado: el disparador imprime "manejarDuplicado -> status=409 CONFLICT body=ApiError[...]"
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(ApiError.de(409, HttpStatus.CONFLICT.getReasonPhrase(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex) {
        // TODO (Paso 2): armar List<String> detalles mapeando ex.getBindingResult().getFieldErrors()
        // a "campo: mensaje", y devolver 400 con ApiError.de(400, ..., "Datos invalidos", detalles)
        // Esperado: el disparador imprime "manejarValidacion -> status=400 BAD_REQUEST body=ApiError[..., detalles=[nombre: El nombre es obligatorio]]"
        List<String> detalles = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .toList();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiError.de(400, HttpStatus.BAD_REQUEST.getReasonPhrase(), "Datos invalidos", detalles));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarGenerico(Exception ex) {
        // TODO (Paso 2): devolver 500 con un mensaje generico (nunca el mensaje/stacktrace interno de ex)
        // Esperado: el disparador imprime "manejarGenerico -> status=500 INTERNAL_SERVER_ERROR body=ApiError[...]"
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiError.de(500, HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(), "Ocurrio un error inesperado"));
    }
}
