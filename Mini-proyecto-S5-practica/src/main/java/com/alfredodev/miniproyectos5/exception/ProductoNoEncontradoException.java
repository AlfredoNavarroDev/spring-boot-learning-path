package com.alfredodev.miniproyectos5.exception;

public class ProductoNoEncontradoException extends RuntimeException {
    public ProductoNoEncontradoException(Long id) {
        // TODO Paso 3: super(...) con un mensaje que incluya el id, ej: "No se encontro el producto con id " + id -- el disparador (PASO 3, ya activo) imprime exProducto.getMessage() al correr
        super((String) null);
    }
}
