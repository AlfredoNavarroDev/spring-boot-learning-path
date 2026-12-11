package org.example;

public class StockNegativoException extends RuntimeException {

    public StockNegativoException(int stock) {
        // TODO (Paso 2): mensaje que incluya el stock inválido (ej. "El stock no puede ser negativo: " + stock)
        // Esperado: Main (bloque PASO 1-2) imprime ese mensaje tal cual al capturar la excepción
        super("TODO");
    }
}
