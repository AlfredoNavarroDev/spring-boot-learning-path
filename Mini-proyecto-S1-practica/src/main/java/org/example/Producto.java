package org.example;

public record Producto(String id, String nombre, double precio, int stock) {

    public Producto {
        // TODO (Paso 1): valida que stock >= 0, sino lanza StockNegativoException(stock)
        // Esperado: Main (bloque PASO 1-2) imprime "Error esperado: <tu mensaje>" al crear un Producto con stock -1
    }
}
