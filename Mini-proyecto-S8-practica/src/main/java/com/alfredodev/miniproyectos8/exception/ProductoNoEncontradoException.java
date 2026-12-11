package com.alfredodev.miniproyectos8.exception;

public class ProductoNoEncontradoException extends RuntimeException {
    public ProductoNoEncontradoException(Long id) {
        // TODO Paso 3 (disparador PASO 5/8: getMessage() debe incluir el id pasado como argumento)
        // super(...) con un mensaje que incluya el id, ej: "No se encontro el producto con id " + id
        super((String) null);
    }
}
