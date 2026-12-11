package com.alfredodev.miniproyectos9.exception;

public class CategoriaNoEncontradaException extends RuntimeException {
    public CategoriaNoEncontradaException(Long id) {
        // TODO Paso 2: super("No se encontro la categoria con id " + id);
        super((String) null); // disparador Paso 2: el mensaje debe incluir el id de la categoria
    }
}
