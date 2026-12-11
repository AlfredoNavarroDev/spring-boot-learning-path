package com.alfredodev.miniproyectos8;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.alfredodev.miniproyectos8.domain.Rol;
import com.alfredodev.miniproyectos8.domain.Usuario;
import com.alfredodev.miniproyectos8.dto.LoginRequest;
import com.alfredodev.miniproyectos8.dto.ProductoRequest;
import com.alfredodev.miniproyectos8.dto.ProductoResponse;
import com.alfredodev.miniproyectos8.dto.RegistroRequest;
import com.alfredodev.miniproyectos8.dto.TokenResponse;
import com.alfredodev.miniproyectos8.dto.UsuarioResponse;
import com.alfredodev.miniproyectos8.exception.EmailDuplicadoException;
import com.alfredodev.miniproyectos8.exception.ProductoNoEncontradoException;
import com.alfredodev.miniproyectos8.repository.UsuarioRepository;
import com.alfredodev.miniproyectos8.security.JwtService;
import com.alfredodev.miniproyectos8.service.AuthService;
import com.alfredodev.miniproyectos8.service.ProductoService;

/**
 * Disparador: ejercita en Java directo (y, donde hace falta, por HTTP contra el propio
 * servidor embebido) lo que ya implementaste en cada Paso del README, en bloques
 * progresivos y en el mismo orden que el "Orden sugerido". Los Pasos 1-2 del README
 * (domain/dto/repository) son de solo lectura y no tienen bloque propio -- se usan aca
 * como setup del PASO 1 de este runner.
 *
 * OJO — orden real de arranque: `SecurityConfig.securityFilterChain(...)` es un @Bean
 * que Spring instancia SIEMPRE al levantar el contexto (no cuando alguien lo pide). Si
 * ese metodo sigue en TODO (Paso 5 del README), la aplicacion entera NO ARRANCA, con
 * cualquier profile -- ni con este disparador ni con `mvn spring-boot:run` normal. Vas a
 * ver la excepcion "TODO" en el log de arranque hasta que completes el Paso 5. Por eso el
 * README solo pide `mvn compile` despues de cada paso; recien tiene sentido intentar
 * CORRER algo (disparador o app) una vez que los Pasos 3, 4 y 5 (JwtService,
 * JwtAuthenticationFilter y SecurityConfig) esten los tres completos.
 *
 * Solo corre con el profile "disparador" -- NO se activa en `mvn test` ni en un
 * `mvn spring-boot:run` normal:
 *
 * <pre>
 *   mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 * </pre>
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final AuthService authService;
    private final ProductoService productoService;

    @Value("${server.port}")
    private String serverPort;

    public DisparadorRunner(JwtService jwtService, UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, AuthService authService,
            ProductoService productoService) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.authService = authService;
        this.productoService = productoService;
    }

    // Extrae un campo string simple de un JSON plano sin sumar una libreria aparte --
    // alcanza para leer el "accessToken" de un TokenResponse en el PASO 7.
    private static String extraerCampoJson(String json, String campo) {
        Matcher m = Pattern.compile("\"" + campo + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }

    @Override
    public void run(String... args) throws Exception {

        // ===== PASO 1: JwtService — rol como claim del JWT =====
        System.out.println("===== PASO 1: JwtService - rol como claim del JWT =====");

        // Pasos 1-2 del README (domain/dto/repository) ya estan completos -- los usamos
        // aca solo como setup: Rol es el enum de 5 roles sobre el que arma todo lo demas.
        System.out.println("Rol.values() -> " + java.util.Arrays.toString(Rol.values()));

        String tokenDemo = jwtService.generarAccessToken("demo@softventas.com", "VENDEDOR");
        System.out.println("generarAccessToken(email, \"VENDEDOR\") -> " + tokenDemo.substring(0, 40) + "...");
        System.out.println("extraerEmail(token) -> " + jwtService.extraerEmail(tokenDemo));
        System.out.println("extraerRol(token)   -> " + jwtService.extraerRol(tokenDemo));
        System.out
                .println("esValido(token, email correcto) -> " + jwtService.esValido(tokenDemo, "demo@softventas.com"));
        System.out.println(
                "esValido(token, email incorrecto) -> " + jwtService.esValido(tokenDemo, "otro@softventas.com"));
        System.out.println("===== FIN PASO 1 =====");

        // TODO: descomentá este bloque completo cuando termines el Paso 4 (ver README).
        // Nota: aunque JwtAuthenticationFilter es el Paso 4, esta app no arranca hasta que
        // el Paso 5 (SecurityConfig) tambien este listo -- ver el comentario grande arriba.
        /*
        // ===== PASO 2: JwtAuthenticationFilter — authorities desde el claim del JWT =====
        System.out.println();
        System.out.println("===== PASO 2: JwtAuthenticationFilter - authorities desde el claim del JWT =====");

        HttpClient http2 = HttpClient.newHttpClient();
        String base2 = "http://localhost:" + serverPort;

        // curl equivalente:
        //   curl -i http://localhost:8088/api/productos
        HttpResponse<String> sinToken = http2.send(
                HttpRequest.newBuilder(URI.create(base2 + "/api/productos")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/productos SIN token -> " + sinToken.statusCode() + " " + sinToken.body());

        // curl equivalente:
        //   curl -i http://localhost:8088/api/productos -H "Authorization: Bearer <token>"
        HttpResponse<String> conToken = http2.send(
                HttpRequest.newBuilder(URI.create(base2 + "/api/productos"))
                        .header("Authorization", "Bearer " + tokenDemo).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/productos CON token (rol " + jwtService.extraerRol(tokenDemo) + ") -> "
                + conToken.statusCode() + " " + conToken.body());
        System.out.println("===== FIN PASO 2 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 5 (ver README)
        /*
        // ===== PASO 3: SecurityConfig + UsuarioDetailsService — login real via AuthenticationManager =====
        System.out.println();
        System.out.println("===== PASO 3: SecurityConfig + UsuarioDetailsService =====");

        String emailSeed = "seed@softventas.com";
        String passwordSeed = "clave12345";
        // AuthService (Paso 6) todavia no esta listo aca -- sembramos el usuario directo
        // por repositorio + PasswordEncoder (los dos ya completos) para poder loguear.
        usuarioRepository.save(Usuario.builder().email(emailSeed)
                .passwordHash(passwordEncoder.encode(passwordSeed)).rol(Rol.ADMINISTRADOR).build());

        Authentication auth = authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(emailSeed, passwordSeed));
        System.out.println("authenticate(" + emailSeed + ", password correcto) -> autenticado="
                + auth.isAuthenticated() + " authorities=" + auth.getAuthorities());
        try {
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(emailSeed, "mala-clave"));
        } catch (Exception ex) {
            System.out.println(
                    "authenticate(" + emailSeed + ", password incorrecto) -> " + ex.getClass().getSimpleName());
        }

        // curl equivalente (demuestra que /api/auth/** es permitAll: nunca da 401/403,
        // aunque el body este vacio a proposito y termine en un error de otro tipo):
        //   curl -i -X POST http://localhost:8088/api/auth/login -H "Content-Type: application/json" -d "{}"
        HttpClient http3 = HttpClient.newHttpClient();
        String base3 = "http://localhost:" + serverPort;
        HttpResponse<String> loginPermitAll = http3.send(
                HttpRequest.newBuilder(URI.create(base3 + "/api/auth/login"))
                        .header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString("{}"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login (permitAll, body vacio a proposito) -> "
                + loginPermitAll.statusCode() + " (nunca 401/403 por estar en /api/auth/**)");
        System.out.println("===== FIN PASO 3 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 6 (ver README)
        /*
        // ===== PASO 4: AuthService — registro y login (via service, sin pasar por HTTP) =====
        System.out.println();
        System.out.println("===== PASO 4: AuthService - registro y login =====");

        String emailNuevo = "vendedor.demo@softventas.com";
        UsuarioResponse registrado = authService.registrar(new RegistroRequest(emailNuevo, "clave12345", Rol.VENDEDOR));
        System.out.println("authService.registrar(...) -> " + registrado);

        TokenResponse tokenLogin = authService.login(new LoginRequest(emailNuevo, "clave12345"));
        System.out.println("authService.login(...) -> tokenType=" + tokenLogin.tokenType());

        try {
            authService.registrar(new RegistroRequest(emailNuevo, "otra-clave", Rol.TECNICO));
        } catch (EmailDuplicadoException ex) {
            System.out.println("registrar(email duplicado) -> EmailDuplicadoException: " + ex.getMessage());
        }
        System.out.println("===== FIN PASO 4 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 7 (ver README)
        /*
        // ===== PASO 5: ProductoService — CRUD plano, sin logica de roles =====
        System.out.println();
        System.out.println("===== PASO 5: ProductoService - CRUD plano =====");

        ProductoResponse creado = productoService.crear(new ProductoRequest("Taladro", 10));
        System.out.println("productoService.crear(...) -> " + creado);
        System.out.println("productoService.listar() -> " + productoService.listar());

        ProductoResponse ajustado = productoService.ajustarStock(creado.id(), 25);
        System.out.println("productoService.ajustarStock(...) -> " + ajustado);

        try {
            productoService.ajustarStock(99999L, 1);
        } catch (ProductoNoEncontradoException ex) {
            System.out.println("ajustarStock(id inexistente) -> ProductoNoEncontradoException: " + ex.getMessage());
        }
        System.out.println("===== FIN PASO 5 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 8 (ver README)
        /*
        // ===== PASO 6: ProductoController — matriz de roles con @PreAuthorize =====
        System.out.println();
        System.out.println("===== PASO 6: ProductoController - matriz de 5 roles x 4 endpoints =====");

        // curl equivalente por rol (repetir con un Bearer distinto por cada uno de los 5
        // roles para ver 200/201/204 en los permitidos y 403 en los prohibidos):
        //   curl -i http://localhost:8088/api/productos -H "Authorization: Bearer <token-ROL>"
        //   curl -i -X POST http://localhost:8088/api/productos -H "Authorization: Bearer <token-ROL>" \
        //        -H "Content-Type: application/json" -d "{\"nombre\":\"X\",\"stock\":1}"
        //   curl -i -X PATCH http://localhost:8088/api/productos/1/stock -H "Authorization: Bearer <token-ROL>" \
        //        -H "Content-Type: application/json" -d "{\"stock\":5}"
        //   curl -i -X DELETE http://localhost:8088/api/productos/1 -H "Authorization: Bearer <token-ROL>"
        HttpClient http6 = HttpClient.newHttpClient();
        String base6 = "http://localhost:" + serverPort;
        ProductoResponse productoParaMatriz = productoService.crear(new ProductoRequest("Producto matriz RBAC", 5));

        for (Rol rol : Rol.values()) {
            String tokenRol = jwtService.generarAccessToken(rol.name().toLowerCase() + "@softventas.com", rol.name());

            HttpResponse<String> get = http6.send(
                    HttpRequest.newBuilder(URI.create(base6 + "/api/productos"))
                            .header("Authorization", "Bearer " + tokenRol).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> post = http6.send(
                    HttpRequest.newBuilder(URI.create(base6 + "/api/productos"))
                            .header("Authorization", "Bearer " + tokenRol).header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString("{\"nombre\":\"Prueba-" + rol + "\",\"stock\":1}"))
                            .build(),
                    HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> patch = http6.send(
                    HttpRequest.newBuilder(URI.create(base6 + "/api/productos/" + productoParaMatriz.id() + "/stock"))
                            .header("Authorization", "Bearer " + tokenRol).header("Content-Type", "application/json")
                            .method("PATCH", HttpRequest.BodyPublishers.ofString("{\"stock\":5}")).build(),
                    HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> delete = http6.send(
                    HttpRequest.newBuilder(URI.create(base6 + "/api/productos/999999"))
                            .header("Authorization", "Bearer " + tokenRol).DELETE().build(),
                    HttpResponse.BodyHandlers.ofString());

            System.out.printf("%-14s GET=%d POST=%d PATCH=%d DELETE=%d%n", rol, get.statusCode(), post.statusCode(),
                    patch.statusCode(), delete.statusCode());
        }
        System.out.println("===== FIN PASO 6 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 9 (ver README)
        /*
        // ===== PASO 7: AuthController — registro y login end-to-end via HTTP =====
        System.out.println();
        System.out.println("===== PASO 7: AuthController - registro y login end-to-end via HTTP =====");

        HttpClient http7 = HttpClient.newHttpClient();
        String base7 = "http://localhost:" + serverPort;
        String emailHttp = "http.demo@softventas.com";

        // curl equivalente:
        //   curl -i -X POST http://localhost:8088/api/auth/registro -H "Content-Type: application/json" \
        //        -d "{\"email\":\"http.demo@softventas.com\",\"password\":\"clave12345\",\"rol\":\"PROPIETARIO\"}"
        String bodyRegistro = "{\"email\":\"" + emailHttp + "\",\"password\":\"clave12345\",\"rol\":\"PROPIETARIO\"}";
        HttpResponse<String> registroHttp = http7.send(
                HttpRequest.newBuilder(URI.create(base7 + "/api/auth/registro"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(bodyRegistro)).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/registro -> " + registroHttp.statusCode() + " " + registroHttp.body());

        // curl equivalente:
        //   curl -i -X POST http://localhost:8088/api/auth/login -H "Content-Type: application/json" \
        //        -d "{\"email\":\"http.demo@softventas.com\",\"password\":\"clave12345\"}"
        String bodyLogin = "{\"email\":\"" + emailHttp + "\",\"password\":\"clave12345\"}";
        HttpResponse<String> loginHttp = http7.send(
                HttpRequest.newBuilder(URI.create(base7 + "/api/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(bodyLogin)).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login -> " + loginHttp.statusCode() + " " + loginHttp.body());

        String tokenReal = extraerCampoJson(loginHttp.body(), "accessToken");
        HttpResponse<String> productosConTokenReal = http7.send(
                HttpRequest.newBuilder(URI.create(base7 + "/api/productos"))
                        .header("Authorization", "Bearer " + tokenReal).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/productos con token real de login -> " + productosConTokenReal.statusCode()
                + " " + productosConTokenReal.body());
        System.out.println("===== FIN PASO 7 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 10 (ver README)
        /*
        // ===== PASO 8: GlobalExceptionHandler — mapeo de excepciones a HTTP =====
        System.out.println();
        System.out.println("===== PASO 8: GlobalExceptionHandler - mapeo de excepciones a HTTP =====");

        HttpClient http8 = HttpClient.newHttpClient();
        String base8 = "http://localhost:" + serverPort;
        String emailHttp8 = "http.demo@softventas.com";
        String bodyRegistro8 = "{\"email\":\"" + emailHttp8 + "\",\"password\":\"clave12345\",\"rol\":\"PROPIETARIO\"}";

        // 409: EmailDuplicadoException (repetir el registro del Paso 7)
        HttpResponse<String> duplicado = http8.send(
                HttpRequest.newBuilder(URI.create(base8 + "/api/auth/registro"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(bodyRegistro8)).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println(
                "POST /api/auth/registro (email duplicado) -> " + duplicado.statusCode() + " " + duplicado.body());

        // 401: BadCredentialsException
        HttpResponse<String> credencialesMalas = http8.send(
                HttpRequest.newBuilder(URI.create(base8 + "/api/auth/login"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"email\":\"" + emailHttp8 + "\",\"password\":\"mala\"}"))
                        .build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login (password incorrecto) -> " + credencialesMalas.statusCode() + " "
                + credencialesMalas.body());

        // 403: AccessDeniedException, la lanza @PreAuthorize cuando el rol no alcanza
        String tokenVendedor = jwtService.generarAccessToken("v2@softventas.com", "VENDEDOR");
        HttpResponse<String> accesoDenegado = http8.send(
                HttpRequest.newBuilder(URI.create(base8 + "/api/productos"))
                        .header("Authorization", "Bearer " + tokenVendedor).header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"nombre\":\"X\",\"stock\":1}")).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/productos con rol VENDEDOR (sin permiso) -> " + accesoDenegado.statusCode()
                + " " + accesoDenegado.body());

        // 404: ProductoNoEncontradoException
        String tokenPropietario = jwtService.generarAccessToken("p2@softventas.com", "PROPIETARIO");
        HttpResponse<String> noEncontrado = http8.send(
                HttpRequest.newBuilder(URI.create(base8 + "/api/productos/888888/stock"))
                        .header("Authorization", "Bearer " + tokenPropietario).header("Content-Type", "application/json")
                        .method("PATCH", HttpRequest.BodyPublishers.ofString("{\"stock\":1}")).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("PATCH /api/productos/888888/stock (id inexistente) -> " + noEncontrado.statusCode() + " "
                + noEncontrado.body());

        // 400: MethodArgumentNotValidException
        HttpResponse<String> validacion = http8.send(
                HttpRequest.newBuilder(URI.create(base8 + "/api/productos"))
                        .header("Authorization", "Bearer " + tokenPropietario).header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString("{\"nombre\":\"\",\"stock\":-1}")).build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/productos (body invalido) -> " + validacion.statusCode() + " " + validacion.body());
        System.out.println("===== FIN PASO 8 =====");
        */
    }
}
