package com.alfredodev.miniproyectos9.exception;

public class SedeNoEncontradaException extends RuntimeException {
    public SedeNoEncontradaException(Long id) {
        // TODO Paso 2: super("No se encontro la sede con id " + id);
        super((String) null); // disparador Paso 2: el mensaje debe incluir el id de la sede
    }
}
