package com.alfredodev.miniproyectos4;

import java.lang.reflect.Method;
import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.MethodParameter;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.alfredodev.miniproyectos4.controller.ProductoController;
import com.alfredodev.miniproyectos4.domain.Producto;
import com.alfredodev.miniproyectos4.dto.PaginaResponse;
import com.alfredodev.miniproyectos4.dto.ProductoRequest;
import com.alfredodev.miniproyectos4.dto.ProductoResponse;
import com.alfredodev.miniproyectos4.exception.ApiError;
import com.alfredodev.miniproyectos4.exception.GlobalExceptionHandler;
import com.alfredodev.miniproyectos4.exception.ProductoDuplicadoException;
import com.alfredodev.miniproyectos4.exception.ProductoNoEncontradoException;
import com.alfredodev.miniproyectos4.service.ProductoService;

/**
 * Disparador: ejercita en Java directo (sin HTTP) lo que ya implementaste en cada Paso del
 * README, en el mismo orden que el "Orden sugerido". Arranca con solo el bloque PASO 2 activo
 * (el Paso 1 del README es de solo lectura -- domain/dto -- y se integra aca como setup) --
 * descomenta el resto a medida que completes cada Paso.
 *
 * Solo corre con el profile "disparador" (no interfiere con "mvn test" ni con
 * "mvn spring-boot:run" normal):
 *
 * mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final ProductoService productoService;
    private final ProductoController productoController;
    private final GlobalExceptionHandler globalExceptionHandler;

    public DisparadorRunner(ProductoService productoService, ProductoController productoController,
            GlobalExceptionHandler globalExceptionHandler) {
        this.productoService = productoService;
        this.productoController = productoController;
        this.globalExceptionHandler = globalExceptionHandler;
    }

    @Override
    public void run(String... args) throws Exception {
        // ===== PASO 2: excepciones de negocio y manejo centralizado =====
        System.out.println("===== PASO 2: excepciones de negocio y manejo centralizado =====");

        // Paso 1 (domain/dto) ya esta completo -- lo usamos aca solo como setup, para tener un
        // Producto/ProductoResponse de muestra antes de ejercitar las excepciones de negocio.
        Producto productoDeMuestra = Producto.builder()
                .id(1L)
                .nombre("Teclado mecanico")
                .categoria("Perifericos")
                .precio(new BigDecimal("250.00"))
                .stock(15)
                .build();
        System.out.println("Producto (dominio) -> " + productoDeMuestra);
        System.out.println("ProductoResponse.desde(...) -> " + ProductoResponse.desde(productoDeMuestra));

        ProductoNoEncontradoException noEncontrado = new ProductoNoEncontradoException(99L);
        System.out.println("ProductoNoEncontradoException(99).getMessage() -> " + noEncontrado.getMessage());

        ProductoDuplicadoException duplicado = new ProductoDuplicadoException("Teclado mecanico");
        System.out.println(
                "ProductoDuplicadoException(\"Teclado mecanico\").getMessage() -> " + duplicado.getMessage());

        ResponseEntity<ApiError> respuestaNoEncontrado = globalExceptionHandler.manejarNoEncontrado(noEncontrado);
        System.out.println("manejarNoEncontrado -> status=" + respuestaNoEncontrado.getStatusCode() + " body="
                + respuestaNoEncontrado.getBody());

        ResponseEntity<ApiError> respuestaDuplicado = globalExceptionHandler.manejarDuplicado(duplicado);
        System.out.println("manejarDuplicado -> status=" + respuestaDuplicado.getStatusCode() + " body="
                + respuestaDuplicado.getBody());

        // Armamos a mano un MethodArgumentNotValidException (lo que Spring construye solo cuando
        // @Valid falla en un request real) para poder probar manejarValidacion sin pasar por HTTP.
        Method metodoCrear = ProductoController.class.getMethod("crear", ProductoRequest.class);
        MethodParameter parametroRequest = new MethodParameter(metodoCrear, 0);
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(
                new ProductoRequest(null, null, null, null), "productoRequest");
        bindingResult.addError(new FieldError("productoRequest", "nombre", "El nombre es obligatorio"));
        MethodArgumentNotValidException excepcionValidacion = new MethodArgumentNotValidException(parametroRequest,
                bindingResult);
        ResponseEntity<ApiError> respuestaValidacion = globalExceptionHandler.manejarValidacion(excepcionValidacion);
        System.out.println("manejarValidacion -> status=" + respuestaValidacion.getStatusCode() + " body="
                + respuestaValidacion.getBody());

        ResponseEntity<ApiError> respuestaGenerica = globalExceptionHandler
                .manejarGenerico(new RuntimeException("fallo interno inesperado"));
        System.out.println("manejarGenerico -> status=" + respuestaGenerica.getStatusCode() + " body="
                + respuestaGenerica.getBody());
        System.out.println("===== FIN PASO 2 =====");

        // TODO: descomenta este bloque completo cuando termines el Paso 3 (ver README)

        // ===== PASO 3: repositorio + service (CRUD en memoria) =====
        System.out.println();
        System.out.println("===== PASO 3: repositorio + service (CRUD en memoria) =====");

        ProductoResponse teclado = productoService
                .crear(new ProductoRequest("Teclado mecanico", "Perifericos", new BigDecimal("250.00"), 15));
        System.out.println("crear(Teclado) -> " + teclado);

        ProductoResponse mouse = productoService
                .crear(new ProductoRequest("Mouse inalambrico", "Perifericos", new BigDecimal("90.00"), 30));
        System.out.println("crear(Mouse) -> " + mouse);

        PaginaResponse<ProductoResponse> pagina = productoService.listar(0, 10);
        System.out.println("listar(0,10) -> total=" + pagina.total() + " contenido=" + pagina.contenido());

        ProductoResponse obtenido = productoService.obtener(teclado.id());
        System.out.println("obtener(" + teclado.id() + ") -> " + obtenido);

        try {
            productoService.crear(new ProductoRequest("teclado mecanico", "Perifericos", new BigDecimal("10.00"), 1));
        } catch (ProductoDuplicadoException ex) {
            System.out.println("crear(nombre duplicado) -> lanzo ProductoDuplicadoException: " + ex.getMessage());
        }

        ProductoResponse mouseActualizado = productoService.actualizar(mouse.id(),
                new ProductoRequest("Mouse inalambrico", "Perifericos", new BigDecimal("85.00"), 28));
        System.out.println("actualizar(" + mouse.id() + ") -> " + mouseActualizado);

        productoService.eliminar(mouse.id());
        System.out.println("eliminar(" + mouse.id() + ") -> ok");

        try {
            productoService.obtener(mouse.id());
        } catch (ProductoNoEncontradoException ex) {
            System.out.println("obtener(id eliminado) -> lanzo ProductoNoEncontradoException: " + ex.getMessage());
        }
        // ===== FIN PASO 3 =====


        // TODO: descomenta este bloque completo cuando termines el Paso 4 (requiere tambien el Paso 3 ya hecho, ver README)

        // ===== PASO 4: endpoints REST (ProductoController llamado directo, sin HTTP) =====
        System.out.println();
        System.out.println("===== PASO 4: endpoints REST (ProductoController llamado directo, sin HTTP) =====");

        ResponseEntity<PaginaResponse<ProductoResponse>> respuestaListar = productoController.listar(0, 10);
        System.out.println(
                "GET /api/productos -> status=" + respuestaListar.getStatusCode() + " body=" + respuestaListar.getBody());

        ResponseEntity<ProductoResponse> respuestaCrear = productoController
                .crear(new ProductoRequest("Monitor 27 pulgadas", "Monitores", new BigDecimal("650.00"), 8));
        System.out.println(
                "POST /api/productos -> status=" + respuestaCrear.getStatusCode() + " body=" + respuestaCrear.getBody());
        Long idMonitor = respuestaCrear.getBody().id();

        ResponseEntity<ProductoResponse> respuestaObtener = productoController.obtener(idMonitor);
        System.out.println("GET /api/productos/" + idMonitor + " -> status=" + respuestaObtener.getStatusCode()
                + " body=" + respuestaObtener.getBody());

        ResponseEntity<ProductoResponse> respuestaActualizar = productoController.actualizar(idMonitor,
                new ProductoRequest("Monitor 27 pulgadas 4K", "Monitores", new BigDecimal("720.00"), 5));
        System.out.println("PUT /api/productos/" + idMonitor + " -> status=" + respuestaActualizar.getStatusCode()
                + " body=" + respuestaActualizar.getBody());

        ResponseEntity<Void> respuestaEliminar = productoController.eliminar(idMonitor);
        System.out.println("DELETE /api/productos/" + idMonitor + " -> status=" + respuestaEliminar.getStatusCode());

        try {
            productoController.obtener(idMonitor);
        } catch (ProductoNoEncontradoException ex) {
            // Llamando al controller en Java directo (sin pasar por el DispatcherServlet) la excepcion
            // no pasa por GlobalExceptionHandler -- eso solo ocurre en un request HTTP real. La
            // capturamos aca para mostrar el mensaje, igual que en el Paso 2 con manejarNoEncontrado.
            System.out.println("GET /api/productos/" + idMonitor + " (eliminado) -> lanzo ProductoNoEncontradoException: "
                    + ex.getMessage());
        }
        // ===== FIN PASO 4 =====

    }
}
