package com.alfredodev.miniproyectos4.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.alfredodev.miniproyectos4.exception.ProductoNoEncontradoException;
import org.springframework.stereotype.Repository;

import com.alfredodev.miniproyectos4.domain.Producto;

/**
 * Repositorio en memoria (todavia sin base de datos, eso es la Semana 5 con Spring Data JPA).
 * ConcurrentHashMap + AtomicLong para que sea seguro ante requests concurrentes.
 */
@Repository
public class ProductoRepository {

    private final Map<Long, Producto> almacen = new ConcurrentHashMap<>();
    private final AtomicLong secuenciaId = new AtomicLong(0);

    public List<Producto> findAll() {
        // TODO (Paso 3): devolver una copia inmutable de los valores del mapa (List.copyOf(almacen.values()))
        // Esperado: tras el Paso 3, el disparador imprime "listar(0,10) -> total=2 contenido=[...]"
        return List.copyOf(almacen.values());
    }

    public Optional<Producto> findById(Long id) {
        // TODO (Paso 3): buscar en el mapa y envolver el resultado en Optional (Optional.ofNullable)
        // Esperado: tras el Paso 3, el disparador imprime "obtener(<id>) -> ProductoResponse[...]"
        return Optional.ofNullable(almacen.get(id));
    }

    public boolean existsByNombre(String nombre) {
        return almacen.values().stream()
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(nombre));
    }

    public Producto save(Producto producto) {
        if (producto.getId() == null) {
            producto.setId(secuenciaId.incrementAndGet());
        }
        almacen.put(producto.getId(), producto);
        return producto;
    }

    public boolean existsById(Long id) {
        // TODO (Paso 3): chequear si el mapa contiene la key (almacen.containsKey)
        // Esperado: tras el Paso 3, eliminar(id inexistente) en el disparador lanza ProductoNoEncontradoException
        try {
            return almacen.containsKey(id);
        } catch (Exception e) {
            throw new ProductoNoEncontradoException(id);
        }
    }

    public void deleteById(Long id) {
        // TODO (Paso 3): eliminar del mapa (almacen.remove)
        // Esperado: tras el Paso 3, obtener(id eliminado) en el disparador lanza ProductoNoEncontradoException
        try {
            almacen.remove(id);
        } catch (Exception e) {
            throw new ProductoNoEncontradoException(id);
        }
    }
}
