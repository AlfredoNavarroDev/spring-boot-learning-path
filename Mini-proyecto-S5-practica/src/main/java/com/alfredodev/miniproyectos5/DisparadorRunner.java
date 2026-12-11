package com.alfredodev.miniproyectos5;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.alfredodev.miniproyectos5.controller.ProductoController;
import com.alfredodev.miniproyectos5.dto.ProductoRequest;
import com.alfredodev.miniproyectos5.dto.ProductoResponse;
import com.alfredodev.miniproyectos5.exception.ApiError;
import com.alfredodev.miniproyectos5.exception.CategoriaNoEncontradaException;
import com.alfredodev.miniproyectos5.exception.GlobalExceptionHandler;
import com.alfredodev.miniproyectos5.exception.ProductoNoEncontradoException;
import com.alfredodev.miniproyectos5.exception.SedeNoEncontradaException;
import com.alfredodev.miniproyectos5.repository.ProductoRepository;
import com.alfredodev.miniproyectos5.service.ProductoService;

/**
 * Disparador: ejercita en Java directo (sin HTTP) lo que vas completando,
 * en bloques por Paso. Corre SOLO con el profile "disparador", nunca en
 * `mvn test` ni en un `mvn spring-boot:run` normal:
 *
 * <pre>
 * docker compose up -d
 * mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 * </pre>
 *
 * Los Pasos 1 y 2 (domain/ y repository/) ya estan completos y no tienen
 * bloque propio: se usan como setup de este runner (las entidades y los
 * repositories que inyectamos abajo). El Paso 3 arranca activo; los Pasos
 * 4 y 5 estan comentados hasta que completes el service/controller.
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final ProductoService productoService;
    private final ProductoController productoController;
    private final ProductoRepository productoRepository;

    public DisparadorRunner(ProductoService productoService, ProductoController productoController,
            ProductoRepository productoRepository) {
        this.productoService = productoService;
        this.productoController = productoController;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // ===== PASO 3: excepciones de dominio + GlobalExceptionHandler =====
        System.out.println("===== PASO 3: excepciones de dominio + GlobalExceptionHandler =====");
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        CategoriaNoEncontradaException exCategoria = new CategoriaNoEncontradaException(99L);
        SedeNoEncontradaException exSede = new SedeNoEncontradaException(88L);
        ProductoNoEncontradoException exProducto = new ProductoNoEncontradoException(77L);
        System.out.println("CategoriaNoEncontradaException(99).getMessage() -> " + exCategoria.getMessage());
        System.out.println("SedeNoEncontradaException(88).getMessage() -> " + exSede.getMessage());
        System.out.println("ProductoNoEncontradoException(77).getMessage() -> " + exProducto.getMessage());

        ResponseEntity<ApiError> respNoEncontrado = handler.manejarNoEncontrado(exProducto);
        System.out.println("manejarNoEncontrado(exProducto) -> status=" + respNoEncontrado.getStatusCode()
                + " body=" + respNoEncontrado.getBody());

        // BindingResult armado a mano: simula lo que Spring genera solo cuando falla
        // un @Valid real sobre un ProductoRequest.
        BindingResult bindingResult = new BeanPropertyBindingResult(
                new ProductoRequest(null, null, null, null, null), "productoRequest");
        bindingResult.addError(new FieldError("productoRequest", "nombre", "El nombre es obligatorio"));
        bindingResult.addError(new FieldError("productoRequest", "precio", "El precio es obligatorio"));
        MethodParameter methodParameter = new MethodParameter(
                ProductoController.class.getMethod("crear", ProductoRequest.class), 0);
        MethodArgumentNotValidException exValidacion = new MethodArgumentNotValidException(methodParameter,
                bindingResult);
        ResponseEntity<ApiError> respValidacion = handler.manejarValidacion(exValidacion);
        System.out.println("manejarValidacion(...) -> status=" + respValidacion.getStatusCode()
                + " body=" + respValidacion.getBody());

        ResponseEntity<ApiError> respGenerico = handler
                .manejarGenerico(new RuntimeException("fallo interno de prueba"));
        System.out.println(
                "manejarGenerico(...) -> status=" + respGenerico.getStatusCode() + " body=" + respGenerico.getBody());
        System.out.println("===== FIN PASO 3 =====");

        // TODO: descomentá este bloque completo cuando termines el Paso 4 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 4: ProductoService (reglas de negocio) =====");
        Page<ProductoResponse> pagina = productoService.listar(PageRequest.of(0, 10, Sort.by("nombre")));
        System.out.println("listar() -> total=" + pagina.getTotalElements());
        pagina.forEach(p -> System.out.println("  " + p.id() + " | " + p.nombre() + " | stock=" + p.stock()
                + " | " + p.categoria() + " | " + p.sede()));

        ProductoResponse teclado = productoService.obtener(1L);
        System.out.println(
                "obtener(1) -> " + teclado.nombre() + " (" + teclado.categoria() + " / " + teclado.sede() + ")");

        List<ProductoResponse> stockBajo = productoService.conStockBajo(1L, 10);
        System.out.println("conStockBajo(sedeId=1, umbral=10) -> " + stockBajo.size() + " producto(s)");
        stockBajo.forEach(p -> System.out.println("  " + p.nombre() + " stock=" + p.stock()));

        // Nombre unico con marca "(disparador)": si corres este bloque mas de una vez,
        // limpiamos el resto de la corrida anterior antes de crear (constraint UNIQUE
        // nombre+sede_id en productos) para que el bloque sea repetible.
        String nombreDemoService = "Mouse inalambrico (disparador)";
        limpiarSiExiste(nombreDemoService, 1L);
        ProductoRequest nuevoService = new ProductoRequest(nombreDemoService, new BigDecimal("49.90"), 20, 1L, 1L);
        ProductoResponse creadoService = productoService.crear(nuevoService);
        System.out.println("crear(...) -> id=" + creadoService.id() + " " + creadoService.nombre() + " stock="
                + creadoService.stock());

        ProductoRequest actualizadoService = new ProductoRequest(nombreDemoService, new BigDecimal("39.90"), 12, 1L,
                1L);
        ProductoResponse resultadoActualizarService = productoService.actualizar(creadoService.id(),
                actualizadoService);
        System.out.println("actualizar(...) -> precio=" + resultadoActualizarService.precio() + " stock="
                + resultadoActualizarService.stock());

        productoService.eliminar(creadoService.id());
        System.out.println("eliminar(" + creadoService.id() + ") -> ok");
        System.out.println("===== FIN PASO 4 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 5 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 5: ProductoController (capa REST) =====");
        ResponseEntity<Page<ProductoResponse>> respListar = productoController
                .listar(PageRequest.of(0, 10, Sort.by("nombre")));
        System.out.println("GET /api/productos -> status=" + respListar.getStatusCode() + " total="
                + respListar.getBody().getTotalElements());

        ResponseEntity<ProductoResponse> respObtener = productoController.obtener(1L);
        System.out.println("GET /api/productos/1 -> status=" + respObtener.getStatusCode() + " body="
                + respObtener.getBody().nombre());

        ResponseEntity<List<ProductoResponse>> respStockBajo = productoController.conStockBajo(2L, 5);
        System.out.println("GET /api/productos/stock-bajo?sedeId=2&umbral=5 -> status="
                + respStockBajo.getStatusCode() + " " + respStockBajo.getBody().size() + " producto(s)");

        String nombreDemoController = "Cable HDMI (disparador)";
        limpiarSiExiste(nombreDemoController, 2L);
        ProductoRequest nuevoController = new ProductoRequest(nombreDemoController, new BigDecimal("15.90"), 30, 3L,
                2L);
        ResponseEntity<ProductoResponse> respCrear = productoController.crear(nuevoController);
        System.out.println(
                "POST /api/productos -> status=" + respCrear.getStatusCode() + " id=" + respCrear.getBody().id());

        Long idDemo = respCrear.getBody().id();
        ProductoRequest actualizadoController = new ProductoRequest(nombreDemoController, new BigDecimal("12.90"),
                25, 3L, 2L);
        ResponseEntity<ProductoResponse> respActualizar = productoController.actualizar(idDemo,
                actualizadoController);
        System.out.println("PUT /api/productos/" + idDemo + " -> status=" + respActualizar.getStatusCode()
                + " precio=" + respActualizar.getBody().precio());

        ResponseEntity<Void> respEliminar = productoController.eliminar(idDemo);
        System.out.println("DELETE /api/productos/" + idDemo + " -> status=" + respEliminar.getStatusCode());
        System.out.println("===== FIN PASO 5 =====");
        */
    }

    // Usa la query derivada existsByNombreAndSedeId (repository/ProductoRepository.java, ya
    // completo, Paso 2) para no duplicar el producto demo si corriste este bloque antes.
    private void limpiarSiExiste(String nombre, Long sedeId) {
        if (productoRepository.existsByNombreAndSedeId(nombre, sedeId)) {
            productoRepository.findAll().stream()
                    .filter(p -> nombre.equals(p.getNombre()))
                    .findFirst()
                    .ifPresent(p -> productoRepository.deleteById(p.getId()));
        }
    }
}
