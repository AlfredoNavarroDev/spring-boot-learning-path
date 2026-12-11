package com.alfredodev.miniproyectos5.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alfredodev.miniproyectos5.dto.ProductoRequest;
import com.alfredodev.miniproyectos5.dto.ProductoResponse;
import com.alfredodev.miniproyectos5.service.ProductoService;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/productos")
@Tag(name = "Productos", description = "CRUD de inventario persistido en PostgreSQL")
public class ProductoController {

    private final ProductoService productoService;

    public ProductoController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping
    public ResponseEntity<Page<ProductoResponse>> listar(Pageable pageable) {
        // TODO Paso 5: ResponseEntity.ok(productoService.listar(pageable)) -- el disparador (PASO 5, comentado) hace GET /api/productos y espera total=3
        throw new UnsupportedOperationException("TODO");
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponse> obtener(@PathVariable Long id) {
        // TODO Paso 5: ResponseEntity.ok(productoService.obtener(id)) -- el disparador (PASO 5, comentado) hace GET /api/productos/1
        throw new UnsupportedOperationException("TODO");
    }

    @GetMapping("/stock-bajo")
    public ResponseEntity<java.util.List<ProductoResponse>> conStockBajo(@RequestParam Long sedeId,
            @RequestParam(defaultValue = "5") int umbral) {
        // TODO Paso 5: ResponseEntity.ok(productoService.conStockBajo(sedeId, umbral)) -- el disparador (PASO 5, comentado) hace GET /api/productos/stock-bajo?sedeId=2&umbral=5
        throw new UnsupportedOperationException("TODO");
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody ProductoRequest request) {
        // TODO Paso 5: ResponseEntity.status(HttpStatus.CREATED).body(productoService.crear(request)) -- el disparador (PASO 5, comentado) hace POST /api/productos y espera status 201
        throw new UnsupportedOperationException("TODO");
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponse> actualizar(@PathVariable Long id,
            @Valid @RequestBody ProductoRequest request) {
        // TODO Paso 5: ResponseEntity.ok(productoService.actualizar(id, request)) -- el disparador (PASO 5, comentado) hace PUT /api/productos/{id} y espera status 200
        throw new UnsupportedOperationException("TODO");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        // TODO Paso 5: productoService.eliminar(id); return ResponseEntity.noContent().build(); -- el disparador (PASO 5, comentado) hace DELETE /api/productos/{id} y espera status 204
        throw new UnsupportedOperationException("TODO");
    }
}
