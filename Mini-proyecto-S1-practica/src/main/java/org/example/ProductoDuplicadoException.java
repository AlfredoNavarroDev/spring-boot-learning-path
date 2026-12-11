package org.example;

public class ProductoDuplicadoException extends RuntimeException {

    public ProductoDuplicadoException(String id) {
        // TODO (Paso 2): mensaje que incluya el id duplicado (ej. "Ya existe un producto con id: " + id)
        // Esperado: Main (bloque PASO 3, tras descomentarlo) imprime ese mensaje al intentar agregar "P1" dos veces
        super("TODO");
    }
}
