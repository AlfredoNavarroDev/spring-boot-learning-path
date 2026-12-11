package com.alfredodev.miniproyectos8.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alfredodev.miniproyectos8.domain.Producto;
import com.alfredodev.miniproyectos8.dto.ProductoRequest;
import com.alfredodev.miniproyectos8.dto.ProductoResponse;
import com.alfredodev.miniproyectos8.exception.ProductoNoEncontradoException;
import com.alfredodev.miniproyectos8.repository.ProductoRepository;

/**
 * Sin logica de autorizacion aca a proposito: quien decide "puede este rol llamar a
 * este metodo" es @PreAuthorize en el controller (ver ProductoController), no el
 * service. El service no sabe que existen roles.
 */
@Service
@Transactional(readOnly = true)
public class ProductoService {

    private final ProductoRepository productoRepository;

    public ProductoService(ProductoRepository productoRepository) {
        this.productoRepository = productoRepository;
    }

    public List<ProductoResponse> listar() {
        // TODO Paso 2 (al correr el disparador PASO 5: devuelve la lista con el producto recien creado)
        // productoRepository.findAll().stream().map(ProductoResponse::desde).toList()
        throw new UnsupportedOperationException("TODO");
    }

    @Transactional
    public ProductoResponse crear(ProductoRequest request) {
        // TODO Paso 2 (al correr el disparador PASO 5: devuelve ProductoResponse con id asignado)
        // Producto producto = Producto.builder().nombre(request.nombre()).stock(request.stock()).build();
        // return ProductoResponse.desde(productoRepository.save(producto));
        throw new UnsupportedOperationException("TODO");
    }

    @Transactional
    public ProductoResponse ajustarStock(Long id, int nuevoStock) {
        // TODO Paso 2 (al correr el disparador PASO 5: devuelve ProductoResponse con el stock ya ajustado;
        // con un id inexistente lanza ProductoNoEncontradoException)
        // Producto producto = productoRepository.findById(id)
        //         .orElseThrow(() -> new ProductoNoEncontradoException(id));
        // producto.setStock(nuevoStock);
        // return ProductoResponse.desde(producto);
        throw new UnsupportedOperationException("TODO");
    }

    @Transactional
    public void eliminar(Long id) {
        // TODO Paso 2 (usado indirectamente por el disparador PASO 6/8 vía DELETE /api/productos/{id})
        // if (!productoRepository.existsById(id)) throw new ProductoNoEncontradoException(id);
        // productoRepository.deleteById(id);
        throw new UnsupportedOperationException("TODO");
    }
}
