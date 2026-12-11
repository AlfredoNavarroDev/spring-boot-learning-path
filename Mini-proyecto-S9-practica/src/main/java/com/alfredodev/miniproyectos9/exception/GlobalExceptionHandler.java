package com.alfredodev.miniproyectos9.exception;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailDuplicadoException.class)
    public ResponseEntity<ApiError> manejarDuplicado(EmailDuplicadoException ex) {
        // TODO Paso 2: 409 con ApiError.de(409, HttpStatus.CONFLICT.getReasonPhrase(), ex.getMessage())
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe devolver 409 con el mensaje de EmailDuplicadoException
    }

    @ExceptionHandler({ ProductoNoEncontradoException.class, CategoriaNoEncontradaException.class,
            SedeNoEncontradaException.class })
    public ResponseEntity<ApiError> manejarNoEncontrado(RuntimeException ex) {
        // TODO Paso 2: 404 con ApiError.de(404, HttpStatus.NOT_FOUND.getReasonPhrase(), ex.getMessage())
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe devolver 404 con el mensaje de la excepcion "no encontrado"
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> manejarCredencialesInvalidas(BadCredentialsException ex) {
        // TODO Paso 2: 401 con ApiError.de(401, HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Credenciales invalidas")
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe devolver 401 "Credenciales invalidas"
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> manejarAccesoDenegado(AccessDeniedException ex) {
        // TODO Paso 2: AccessDeniedException la lanza @PreAuthorize cuando el rol autenticado
        // no alcanza: mapearla a 403 con ApiError.de(403, HttpStatus.FORBIDDEN.getReasonPhrase(),
        // "Tu rol no tiene permiso para esta operacion")
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2/4: debe devolver 403 cuando el rol no alcanza para el @PreAuthorize
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex) {
        // TODO Paso 2: mapear ex.getBindingResult().getFieldErrors() a List<String> "campo: mensaje"
        // y devolver 400 con ApiError.de(400, ..., "Datos invalidos", detalles)
        throw new UnsupportedOperationException("TODO"); // disparador Paso 4 (curl): debe devolver 400 con el detalle de campos invalidos
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarGenerico(Exception ex) {
        // TODO Paso 2: 500 con ApiError.de(500, HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
        // "Ocurrio un error inesperado")
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe devolver 500 generico
    }
}
