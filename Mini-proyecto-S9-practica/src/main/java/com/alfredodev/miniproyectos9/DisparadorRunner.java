package com.alfredodev.miniproyectos9;

import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.alfredodev.miniproyectos9.domain.Categoria;
import com.alfredodev.miniproyectos9.domain.Producto;
import com.alfredodev.miniproyectos9.domain.Rol;
import com.alfredodev.miniproyectos9.domain.Sede;
import com.alfredodev.miniproyectos9.domain.Usuario;
import com.alfredodev.miniproyectos9.dto.LoginRequest;
import com.alfredodev.miniproyectos9.dto.ProductoRequest;
import com.alfredodev.miniproyectos9.dto.ProductoResponse;
import com.alfredodev.miniproyectos9.dto.RegistroRequest;
import com.alfredodev.miniproyectos9.dto.TokenResponse;
import com.alfredodev.miniproyectos9.dto.UsuarioResponse;
import com.alfredodev.miniproyectos9.exception.CategoriaNoEncontradaException;
import com.alfredodev.miniproyectos9.exception.EmailDuplicadoException;
import com.alfredodev.miniproyectos9.exception.GlobalExceptionHandler;
import com.alfredodev.miniproyectos9.exception.ProductoNoEncontradoException;
import com.alfredodev.miniproyectos9.repository.CategoriaRepository;
import com.alfredodev.miniproyectos9.repository.ProductoRepository;
import com.alfredodev.miniproyectos9.repository.SedeRepository;
import com.alfredodev.miniproyectos9.repository.UsuarioRepository;
import com.alfredodev.miniproyectos9.security.JwtService;
import com.alfredodev.miniproyectos9.security.UsuarioDetailsService;
import com.alfredodev.miniproyectos9.service.AuthService;
import com.alfredodev.miniproyectos9.service.ProductoService;

/**
 * Disparador manual de la Semana 9 (sistema de inventario completo).
 *
 * Ejercita en Java directo, en bloques progresivos por Paso, lo que ya
 * implementaste en el codigo de negocio. Para lo HTTP-bound (login, roles)
 * usa el propio servidor embebido, que ya esta arriba cuando este runner
 * corre (los CommandLineRunner se ejecutan despues de que Tomcat arranca).
 *
 * Solo corre con el profile "disparador" — NO se activa en `mvn test` ni en
 * un `mvn spring-boot:run` normal:
 *
 * <pre>
 *   mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 * </pre>
 *
 * Requiere Postgres arriba (ver docker-compose.yml — o
 * `docker compose up -d postgres` y despues `mvn spring-boot:run
 * -Dspring-boot.run.profiles=disparador`).
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final SedeRepository sedeRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UsuarioDetailsService usuarioDetailsService;
    private final GlobalExceptionHandler globalExceptionHandler;
    private final AuthService authService;
    private final ProductoService productoService;

    @Value("${server.port}")
    private String serverPort;

    public DisparadorRunner(CategoriaRepository categoriaRepository, SedeRepository sedeRepository,
            ProductoRepository productoRepository, UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder, JwtService jwtService, UsuarioDetailsService usuarioDetailsService,
            GlobalExceptionHandler globalExceptionHandler, AuthService authService, ProductoService productoService) {
        this.categoriaRepository = categoriaRepository;
        this.sedeRepository = sedeRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.usuarioDetailsService = usuarioDetailsService;
        this.globalExceptionHandler = globalExceptionHandler;
        this.authService = authService;
        this.productoService = productoService;
    }

    @Override
    public void run(String... args) throws Exception {

        // ===== PASO 2: seguridad y errores (JwtService, PasswordEncoder, UsuarioDetailsService, GlobalExceptionHandler) =====
        System.out.println("===== PASO 2: seguridad y errores =====");

        System.out.println("-- setup (Paso 1, ya completo): dominio sembrado por Flyway --");
        for (Categoria categoria : categoriaRepository.findAll()) {
            System.out.println("categoria -> id=" + categoria.getId() + ", nombre=" + categoria.getNombre());
        }
        for (Sede sede : sedeRepository.findAll()) {
            System.out.println("sede -> id=" + sede.getId() + ", nombre=" + sede.getNombre() + ", ciudad=" + sede.getCiudad());
        }
        Page<Producto> productosSembrados = productoRepository.findAll(PageRequest.of(0, 10));
        for (Producto producto : productosSembrados) {
            System.out.println("producto -> id=" + producto.getId() + ", nombre=" + producto.getNombre()
                    + ", categoria=" + producto.getCategoria().getNombre() + ", sede=" + producto.getSede().getNombre());
        }

        System.out.println("-- PasswordEncoder --");
        String passwordPlana = "clave12345";
        String hash = passwordEncoder.encode(passwordPlana);
        System.out.println("encode(\"" + passwordPlana + "\") -> " + hash.substring(0, 10) + "... (bcrypt, largo=" + hash.length() + ")");
        System.out.println("matches(\"" + passwordPlana + "\", hash) -> " + passwordEncoder.matches(passwordPlana, hash));
        System.out.println("matches(\"otra\", hash) -> " + passwordEncoder.matches("otra", hash));

        System.out.println("-- Usuario de prueba directo por repositorio (AuthService.registrar es Paso 3, todavia no) --");
        Usuario usuarioPrueba = Usuario.builder().email("seguridad.demo@inventario.com").passwordHash(hash)
                .rol(Rol.ADMINISTRADOR).build();
        usuarioPrueba = usuarioRepository.save(usuarioPrueba);
        System.out.println("usuario guardado -> id=" + usuarioPrueba.getId() + ", email=" + usuarioPrueba.getEmail()
                + ", rol=" + usuarioPrueba.getRol());

        System.out.println("-- JwtService --");
        String token = jwtService.generarAccessToken(usuarioPrueba.getEmail(), usuarioPrueba.getRol().name());
        System.out.println("generarAccessToken -> " + token.substring(0, 20) + "...");
        System.out.println("extraerEmail(token) -> " + jwtService.extraerEmail(token));
        System.out.println("extraerRol(token) -> " + jwtService.extraerRol(token));
        System.out.println("esValido(token, email correcto) -> " + jwtService.esValido(token, usuarioPrueba.getEmail()));
        System.out.println("esValido(token, email incorrecto) -> " + jwtService.esValido(token, "otro@inventario.com"));

        System.out.println("-- UsuarioDetailsService --");
        UserDetails details = usuarioDetailsService.loadUserByUsername(usuarioPrueba.getEmail());
        System.out.println("loadUserByUsername -> username=" + details.getUsername() + ", authorities=" + details.getAuthorities());

        System.out.println("-- GlobalExceptionHandler (invocado en Java directo, sin pasar por HTTP) --");
        System.out.println("manejarDuplicado -> " + globalExceptionHandler
                .manejarDuplicado(new EmailDuplicadoException(usuarioPrueba.getEmail())).getStatusCode() + " "
                + globalExceptionHandler.manejarDuplicado(new EmailDuplicadoException(usuarioPrueba.getEmail())).getBody());
        System.out.println("manejarNoEncontrado -> " + globalExceptionHandler
                .manejarNoEncontrado(new ProductoNoEncontradoException(999L)).getStatusCode() + " "
                + globalExceptionHandler.manejarNoEncontrado(new ProductoNoEncontradoException(999L)).getBody());
        System.out.println("manejarCredencialesInvalidas -> " + globalExceptionHandler
                .manejarCredencialesInvalidas(new BadCredentialsException("Bad credentials")).getStatusCode() + " "
                + globalExceptionHandler.manejarCredencialesInvalidas(new BadCredentialsException("Bad credentials")).getBody());
        System.out.println("manejarAccesoDenegado -> " + globalExceptionHandler
                .manejarAccesoDenegado(new AccessDeniedException("Access is denied")).getStatusCode() + " "
                + globalExceptionHandler.manejarAccesoDenegado(new AccessDeniedException("Access is denied")).getBody());
        System.out.println("manejarGenerico -> " + globalExceptionHandler
                .manejarGenerico(new RuntimeException("algo raro")).getStatusCode() + " "
                + globalExceptionHandler.manejarGenerico(new RuntimeException("algo raro")).getBody());
        System.out.println("===== FIN PASO 2 =====");

        // TODO: descomentá este bloque completo cuando termines el Paso 3 (ver README)
        /*
        // ===== PASO 3: AuthService + ProductoService =====
        System.out.println("===== PASO 3: AuthService + ProductoService =====");

        System.out.println("-- AuthService.registrar --");
        RegistroRequest registro = new RegistroRequest("vendedor.demo@inventario.com", "clave12345", Rol.VENDEDOR);
        UsuarioResponse creado = authService.registrar(registro);
        System.out.println("registrar -> " + creado);

        try {
            authService.registrar(registro);
        } catch (EmailDuplicadoException ex) {
            System.out.println("registrar duplicado -> " + ex.getMessage());
        }

        System.out.println("-- AuthService.login --");
        TokenResponse token3 = authService.login(new LoginRequest("vendedor.demo@inventario.com", "clave12345"));
        System.out.println("login -> tokenType=" + token3.tokenType() + ", accessToken(len)=" + token3.accessToken().length());

        try {
            authService.login(new LoginRequest("vendedor.demo@inventario.com", "claveMala"));
        } catch (Exception ex) {
            System.out.println("login credenciales invalidas -> " + ex.getClass().getSimpleName() + ": " + ex.getMessage());
        }

        System.out.println("-- ProductoService --");
        Page<ProductoResponse> pagina = productoService.listar(PageRequest.of(0, 10));
        System.out.println("listar -> total=" + pagina.getTotalElements() + ", primero=" + pagina.getContent().get(0));

        ProductoRequest nuevoProducto = new ProductoRequest("Mouse inalambrico", new BigDecimal("79.90"), 20, 1L, 1L);
        ProductoResponse productoCreado = productoService.crear(nuevoProducto);
        System.out.println("crear -> " + productoCreado);

        try {
            productoService.crear(new ProductoRequest("Producto fantasma", BigDecimal.TEN, 1, 999L, 1L));
        } catch (CategoriaNoEncontradaException ex) {
            System.out.println("crear categoria inexistente -> " + ex.getMessage());
        }

        ProductoResponse actualizado = productoService.ajustarStock(productoCreado.id(), 5);
        System.out.println("ajustarStock -> stock=" + actualizado.stock());

        productoService.eliminar(productoCreado.id());
        try {
            productoService.obtener(productoCreado.id());
        } catch (ProductoNoEncontradoException ex) {
            System.out.println("obtener tras eliminar -> " + ex.getMessage());
        }
        // ===== FIN PASO 3 =====
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 4 (ver README)
        /*
        // ===== PASO 4: endpoints REST (AuthController + ProductoController) =====
        System.out.println("===== PASO 4: endpoints REST =====");

        HttpClient http = HttpClient.newHttpClient();
        String base = "http://localhost:" + serverPort;

        String registroJson = "{\"email\":\"abastecedor.demo@inventario.com\",\"password\":\"clave12345\",\"rol\":\"ABASTECEDOR\"}";
        HttpResponse<String> registroResp = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/registro"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registroJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/registro -> " + registroResp.statusCode() + " " + registroResp.body());

        String loginJson = "{\"email\":\"abastecedor.demo@inventario.com\",\"password\":\"clave12345\"}";
        HttpResponse<String> loginResp = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login -> " + loginResp.statusCode() + " " + loginResp.body());

        String accessToken = loginResp.body().replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");

        HttpResponse<String> sinToken = http.send(HttpRequest.newBuilder(URI.create(base + "/api/productos")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/productos sin token -> " + sinToken.statusCode());

        HttpResponse<String> conToken = http.send(HttpRequest.newBuilder(URI.create(base + "/api/productos"))
                .header("Authorization", "Bearer " + accessToken).GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/productos con token -> " + conToken.statusCode() + " " + conToken.body());

        String productoJson = "{\"nombre\":\"Webcam HD\",\"precio\":149.90,\"stock\":10,\"categoriaId\":1,\"sedeId\":1}";
        HttpResponse<String> crearComoAbastecedor = http.send(HttpRequest.newBuilder(URI.create(base + "/api/productos"))
                .header("Authorization", "Bearer " + accessToken).header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(productoJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/productos (ABASTECEDOR, permitido) -> " + crearComoAbastecedor.statusCode() + " " + crearComoAbastecedor.body());

        HttpResponse<String> borrarComoAbastecedor = http.send(HttpRequest.newBuilder(URI.create(base + "/api/productos/1"))
                .header("Authorization", "Bearer " + accessToken).DELETE().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("DELETE /api/productos/1 (ABASTECEDOR, prohibido por @PreAuthorize) -> " + borrarComoAbastecedor.statusCode() + " " + borrarComoAbastecedor.body());
        // ===== FIN PASO 4 =====
        */
    }
}
