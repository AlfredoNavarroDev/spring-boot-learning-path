package com.alfredodev.miniproyectos5.exception;

public class SedeNoEncontradaException extends RuntimeException {
    public SedeNoEncontradaException(Long id) {
        // TODO Paso 3: super(...) con un mensaje que incluya el id, ej: "No se encontro la sede con id " + id -- el disparador (PASO 3, ya activo) imprime exSede.getMessage() al correr
        super((String) null);
    }
}
