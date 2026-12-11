package com.alfredodev.miniproyectos7;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.alfredodev.miniproyectos7.controller.AuthController;
import com.alfredodev.miniproyectos7.controller.PerfilController;
import com.alfredodev.miniproyectos7.domain.Usuario;
import com.alfredodev.miniproyectos7.dto.LoginRequest;
import com.alfredodev.miniproyectos7.dto.RegistroRequest;
import com.alfredodev.miniproyectos7.dto.TokenResponse;
import com.alfredodev.miniproyectos7.dto.UsuarioResponse;
import com.alfredodev.miniproyectos7.exception.ApiError;
import com.alfredodev.miniproyectos7.exception.EmailDuplicadoException;
import com.alfredodev.miniproyectos7.exception.GlobalExceptionHandler;
import com.alfredodev.miniproyectos7.repository.UsuarioRepository;
import com.alfredodev.miniproyectos7.security.JwtService;
import com.alfredodev.miniproyectos7.security.UsuarioDetailsService;
import com.alfredodev.miniproyectos7.service.AuthService;

/**
 * Disparador: ejercita en Java directo, en bloques progresivos por Paso, lo que ya
 * implementaste en el codigo de negocio (mismo orden que el "Orden sugerido" del README).
 * Arranca con solo el bloque PASO 2 activo (el Paso 1 del README es domain/dto/repository,
 * ya completo, sin TODO) -- descomenta el resto a medida que completes cada Paso.
 *
 * OJO con el orden de los bloques en este archivo: el Paso 4 (JwtAuthenticationFilter) no
 * tiene bloque propio aca. Es un filtro de servlet -- su unico punto de entrada real es
 * doFilterInternal(HttpServletRequest, HttpServletResponse, FilterChain), objetos que no
 * existen fuera de un request HTTP real, y ademas para verlo "funcionar" hace falta un
 * endpoint protegido que responda de verdad, es decir el Paso 6 (PerfilController) ya hecho.
 * Por eso se verifica junto con el Paso 6, en la segunda mitad de ese bloque: el
 * CommandLineRunner corre DESPUES de que el Tomcat embebido ya arranco, asi que ahi mismo
 * usamos HttpClient para pegarle al servidor real (esto SI ejercita SecurityConfig +
 * JwtAuthenticationFilter + los controllers tal como los ve un cliente HTTP de verdad, cosa
 * que llamar a los metodos Java directo no puede probar). Como smoke-test adicional (no
 * reemplaza este runner, lo complementa) tambien tenes los curls equivalentes en el README.
 *
 * Solo corre con el profile "disparador" -- NO se activa en `mvn test` ni en un
 * `mvn spring-boot:run` normal:
 *
 * mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioDetailsService usuarioDetailsService;
    private final AuthService authService;
    private final AuthController authController;
    private final PerfilController perfilController;
    private final GlobalExceptionHandler globalExceptionHandler;

    @Value("${server.port}")
    private String serverPort;

    public DisparadorRunner(JwtService jwtService, UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder, UsuarioDetailsService usuarioDetailsService, AuthService authService,
            AuthController authController, PerfilController perfilController,
            GlobalExceptionHandler globalExceptionHandler) {
        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.usuarioDetailsService = usuarioDetailsService;
        this.authService = authService;
        this.authController = authController;
        this.perfilController = perfilController;
        this.globalExceptionHandler = globalExceptionHandler;
    }

    @Override
    public void run(String... args) throws Exception {
        // ===== PASO 2: JwtService — emitir y validar JWT =====
        System.out.println("\n===== PASO 2: JwtService — emitir y validar JWT =====");

        // Paso 1 (domain/dto/repository) ya esta completo -- no hace falta setup propio aca,
        // JwtService no sabe nada de usuarios de base de datos (responsabilidad unica).
        String tokenDemo = jwtService.generarAccessToken("demo@correo.com", "CLIENTE");
        System.out.println("generarAccessToken(\"demo@correo.com\", \"CLIENTE\") -> " + tokenDemo);
        System.out.println("extraerEmail(token) -> " + jwtService.extraerEmail(tokenDemo));
        System.out.println(
                "esValido(token, \"demo@correo.com\") -> " + jwtService.esValido(tokenDemo, "demo@correo.com"));
        System.out.println(
                "esValido(token, \"otro@correo.com\") -> " + jwtService.esValido(tokenDemo, "otro@correo.com"));
        System.out.println("===== FIN PASO 2 =====");

        // TODO: descomentá este bloque completo cuando termines el Paso 3 (ver README)
        /*
        // ===== PASO 3: UsuarioDetailsService — puente UsuarioRepository -> UserDetails =====
        System.out.println("\n===== PASO 3: UsuarioDetailsService — puente UsuarioRepository -> UserDetails =====");

        // Usuario de prueba insertado directo por repositorio (AuthService.registrar todavia
        // no esta hecho, es el Paso 5): si ya corriste este bloque antes, lo borramos primero
        // para que el disparador se pueda re-ejecutar sin chocar con el email unico.
        usuarioRepository.findByEmail("detalle@correo.com").ifPresent(usuarioRepository::delete);
        Usuario usuarioDetalle = Usuario.builder().email("detalle@correo.com")
                .passwordHash(passwordEncoder.encode("clave12345")).rol("CLIENTE").build();
        usuarioRepository.save(usuarioDetalle);

        UserDetails userDetails = usuarioDetailsService.loadUserByUsername("detalle@correo.com");
        System.out.println("loadUserByUsername(\"detalle@correo.com\") -> username=" + userDetails.getUsername()
                + ", authorities=" + userDetails.getAuthorities());

        try {
            usuarioDetailsService.loadUserByUsername("no-existe@correo.com");
        } catch (UsernameNotFoundException ex) {
            System.out.println(
                    "loadUserByUsername(\"no-existe@correo.com\") -> UsernameNotFoundException: " + ex.getMessage());
        }

        // SecurityConfig.securityFilterChain no se puede llamar en Java directo (necesita un
        // HttpSecurity real de un contexto web arrancando) -- si este runner llego hasta aca sin
        // que el contexto fallara al levantar, es porque ese bean ya no tira UnsupportedOperationException.
        System.out.println("(SecurityConfig ya no rompe el arranque del contexto: revisalo con los curls del "
                + "Paso 3/4 en el README una vez que tambien tengas el Paso 4 y el Paso 6 hechos)");
        System.out.println("===== FIN PASO 3 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 5 (ver README)
        /*
        // ===== PASO 5: AuthService — registro y login =====
        System.out.println("\n===== PASO 5: AuthService — registro y login =====");

        usuarioRepository.findByEmail("ana@correo.com").ifPresent(usuarioRepository::delete);
        UsuarioResponse registrado = authService.registrar(new RegistroRequest("ana@correo.com", "clave12345"));
        System.out.println("registrar(...) -> " + registrado);

        try {
            authService.registrar(new RegistroRequest("ana@correo.com", "clave12345"));
        } catch (EmailDuplicadoException ex) {
            System.out.println("registrar(...) repetido -> EmailDuplicadoException: " + ex.getMessage());
        }

        TokenResponse tokenResponse = authService.login(new LoginRequest("ana@correo.com", "clave12345"));
        System.out.println("login(...) -> " + tokenResponse);

        try {
            authService.login(new LoginRequest("ana@correo.com", "password-incorrecta"));
        } catch (BadCredentialsException ex) {
            System.out.println("login(...) con password incorrecta -> BadCredentialsException: " + ex.getMessage());
        }
        System.out.println("===== FIN PASO 5 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 6 (requiere tambien
        // el Paso 3 y el Paso 4 ya hechos para la segunda mitad, con HTTP real -- ver README)
        /*
        // ===== PASO 6: Controllers + GlobalExceptionHandler (Java directo) =====
        System.out.println("\n===== PASO 6: Controllers + GlobalExceptionHandler (Java directo) =====");

        usuarioRepository.findByEmail("beto@correo.com").ifPresent(usuarioRepository::delete);
        ResponseEntity<UsuarioResponse> registroResp = authController
                .registrar(new RegistroRequest("beto@correo.com", "clave12345"));
        System.out.println(
                "authController.registrar(...) -> status=" + registroResp.getStatusCode() + ", body=" + registroResp.getBody());

        ResponseEntity<TokenResponse> loginResp = authController.login(new LoginRequest("beto@correo.com", "clave12345"));
        System.out.println("authController.login(...) -> status=" + loginResp.getStatusCode() + ", body=" + loginResp.getBody());

        // Llamado en Java directo no hay un Principal real poblado por el SecurityContext (eso
        // solo pasa en un request HTTP real, ver la segunda mitad de este bloque): armamos uno
        // a mano solo para poder invocar el metodo.
        Principal principalDemo = () -> "beto@correo.com";
        ResponseEntity<String> perfilResp = perfilController.miPerfil(principalDemo);
        System.out.println("perfilController.miPerfil(...) -> status=" + perfilResp.getStatusCode() + ", body=" + perfilResp.getBody());

        ResponseEntity<ApiError> duplicadoResp = globalExceptionHandler
                .manejarDuplicado(new EmailDuplicadoException("beto@correo.com"));
        System.out.println("manejarDuplicado(...) -> status=" + duplicadoResp.getStatusCode() + ", body=" + duplicadoResp.getBody());

        ResponseEntity<ApiError> credencialesResp = globalExceptionHandler
                .manejarCredencialesInvalidas(new BadCredentialsException("bad"));
        System.out.println(
                "manejarCredencialesInvalidas(...) -> status=" + credencialesResp.getStatusCode() + ", body=" + credencialesResp.getBody());
        System.out.println("(manejarValidacion/400 y manejarGenerico/500 los dispara el DispatcherServlet real "
                + "con un @Valid que falla -- ver el POST /api/auth/registro invalido mas abajo)");
        System.out.println("===== FIN PASO 6 (Java directo) =====");

        // ===== PASO 6 (parte 2): flujo HTTP real (SecurityConfig + JwtAuthenticationFilter + Controllers) =====
        // Esto SI pasa por el DispatcherServlet y la cadena de filtros de verdad -- el
        // CommandLineRunner corre despues de que Tomcat ya esta arriba.
        System.out.println("\n===== PASO 6 (parte 2): flujo HTTP real end-to-end =====");
        HttpClient http = HttpClient.newHttpClient();
        String base = "http://localhost:" + serverPort;

        String registroJson = "{\"email\":\"http.demo@correo.com\",\"password\":\"clave12345\"}";
        HttpResponse<String> httpRegistro = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/registro"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registroJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/registro -> " + httpRegistro.statusCode() + " " + httpRegistro.body());

        HttpResponse<String> httpRegistroDup = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/registro"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registroJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/registro (duplicado) -> " + httpRegistroDup.statusCode() + " " + httpRegistroDup.body());

        String registroInvalidoJson = "{\"email\":\"no-es-un-email\",\"password\":\"123\"}";
        HttpResponse<String> httpRegistroInvalido = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/registro"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(registroInvalidoJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/registro (invalido) -> " + httpRegistroInvalido.statusCode() + " " + httpRegistroInvalido.body());

        String loginJson = "{\"email\":\"http.demo@correo.com\",\"password\":\"clave12345\"}";
        HttpResponse<String> httpLogin = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login -> " + httpLogin.statusCode() + " " + httpLogin.body());
        String accessToken = httpLogin.body().replaceAll(".*\"accessToken\":\"([^\"]+)\".*", "$1");

        String loginMalJson = "{\"email\":\"http.demo@correo.com\",\"password\":\"password-incorrecta\"}";
        HttpResponse<String> httpLoginMal = http.send(HttpRequest.newBuilder(URI.create(base + "/api/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(loginMalJson)).build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("POST /api/auth/login (password incorrecta) -> " + httpLoginMal.statusCode() + " " + httpLoginMal.body());

        HttpResponse<String> httpPerfilSinToken = http.send(HttpRequest.newBuilder(URI.create(base + "/api/perfil")).GET().build(),
                HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/perfil (sin token) -> " + httpPerfilSinToken.statusCode() + " " + httpPerfilSinToken.body());

        HttpResponse<String> httpPerfilTokenInvalido = http.send(HttpRequest.newBuilder(URI.create(base + "/api/perfil"))
                .header("Authorization", "Bearer token-invalido").GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/perfil (token invalido) -> " + httpPerfilTokenInvalido.statusCode() + " " + httpPerfilTokenInvalido.body());

        HttpResponse<String> httpPerfilOk = http.send(HttpRequest.newBuilder(URI.create(base + "/api/perfil"))
                .header("Authorization", "Bearer " + accessToken).GET().build(), HttpResponse.BodyHandlers.ofString());
        System.out.println("GET /api/perfil (token valido) -> " + httpPerfilOk.statusCode() + " " + httpPerfilOk.body());
        System.out.println("===== FIN PASO 6 (parte 2) =====");
        */
    }
}
