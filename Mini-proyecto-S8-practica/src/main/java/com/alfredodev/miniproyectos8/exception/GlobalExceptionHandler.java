package com.alfredodev.miniproyectos8.exception;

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
        // TODO Paso 3 (disparador PASO 8: registro con email duplicado -> 409)
        // devolver 409 con ApiError.de(409, HttpStatus.CONFLICT.getReasonPhrase(), ex.getMessage())
        throw new UnsupportedOperationException("TODO");
    }

    @ExceptionHandler(ProductoNoEncontradoException.class)
    public ResponseEntity<ApiError> manejarNoEncontrado(ProductoNoEncontradoException ex) {
        // TODO Paso 3 (disparador PASO 8: ajustar stock de un id inexistente -> 404)
        // devolver 404 con ApiError.de(404, HttpStatus.NOT_FOUND.getReasonPhrase(), ex.getMessage())
        throw new UnsupportedOperationException("TODO");
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> manejarCredencialesInvalidas(BadCredentialsException ex) {
        // TODO Paso 3 (disparador PASO 8: login con password incorrecto -> 401)
        // devolver 401 con ApiError.de(401, HttpStatus.UNAUTHORIZED.getReasonPhrase(), "Credenciales invalidas")
        throw new UnsupportedOperationException("TODO");
    }

    // AccessDeniedException la lanza @PreAuthorize cuando el rol autenticado no alcanza:
    // se mapea explicitamente a 403 (equivalente al RolesGuard devolviendo Forbidden en Nest).
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> manejarAccesoDenegado(AccessDeniedException ex) {
        // TODO Paso 3 (disparador PASO 8: POST /api/productos con rol VENDEDOR -> 403 con este body;
        // OJO, el 403 del PASO 2/6 sin autenticar en absoluto viene vacio, antes de llegar aca -
        // ver el comentario grande en DisparadorRunner)
        // devolver 403 con ApiError.de(403, HttpStatus.FORBIDDEN.getReasonPhrase(),
        // "Tu rol no tiene permiso para esta operacion")
        throw new UnsupportedOperationException("TODO");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> manejarValidacion(MethodArgumentNotValidException ex) {
        // TODO Paso 3 (disparador PASO 8: POST /api/productos con nombre vacio y stock negativo -> 400
        // con "detalles" listando ambos campos)
        // mapear ex.getBindingResult().getFieldErrors() a List<String> "campo: mensaje"
        // y devolver 400 con ApiError.de(400, ..., "Datos invalidos", detalles)
        throw new UnsupportedOperationException("TODO");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> manejarGenerico(Exception ex) {
        // TODO Paso 3 (fallback generico; el disparador no dispara este caso a proposito, no hay
        // 500 esperado en el happy path de los 8 PASO)
        // devolver 500 con ApiError.de(500, ..., "Ocurrio un error inesperado")
        throw new UnsupportedOperationException("TODO");
    }
}
