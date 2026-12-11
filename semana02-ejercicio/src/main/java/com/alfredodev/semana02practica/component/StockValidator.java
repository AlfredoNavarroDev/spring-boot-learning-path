package com.alfredodev.semana02practica.component;

import com.alfredodev.semana02practica.entity.Producto;
import org.springframework.stereotype.Component;

// @Component es el estereotipo genérico: es un bean manejado por Spring,
// pero NO es ni @Service (negocio) ni @Repository (datos).
//
// Acá vive lógica de validación reusable, extraída a su propia clase
// (Single Responsibility): InventarioService no necesita saber CÓMO se
// valida el stock, solo si está bajo o no.
@Component
public class StockValidator {

    // TODO (Paso 4): estaBajo(Producto, int umbral) [disparador: lo usa PASO 4-5 vía InventarioService.revisarStock]
    //   -> producto != null && producto.stock() <= umbral
    public boolean estaBajo(Producto producto, int umbral) {
        throw new UnsupportedOperationException("TODO: implementar estaBajo");
    }

    // TODO (Paso 4): noExiste(Producto) -> producto == null [disparador: lo usa PASO 4-5 vía InventarioService.revisarStock]
    public boolean noExiste(Producto producto) {
        throw new UnsupportedOperationException("TODO: implementar noExiste");
    }
}
