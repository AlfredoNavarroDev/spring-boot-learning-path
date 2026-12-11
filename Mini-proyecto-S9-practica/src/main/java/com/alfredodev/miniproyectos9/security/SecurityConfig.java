package com.alfredodev.miniproyectos9.security;

import java.time.Instant;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        // TODO Paso 2:
        // http.csrf(csrf -> csrf.disable())
        //     .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        //     .authorizeHttpRequests(auth -> auth
        //             .requestMatchers("/api/auth/**", "/swagger-ui/**", "/v3/api-docs/**", "/actuator/health")
        //             .permitAll().anyRequest().authenticated())
        //     .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
        //     // Sin esto, un request anonimo contra anyRequest().authenticated() lo resuelve
        //     // Spring Security como AccessDeniedException (403) en vez de AuthenticationException
        //     // (401) -- el rol ANONYMOUS "esta autenticado", asi que nunca llega solo con
        //     // @PreAuthorize/reglas de authorizeHttpRequests. Este entry point intercepta ese
        //     // caso puntual (no autenticado) y responde 401 con el mismo shape de ApiError
        //     // que usa GlobalExceptionHandler, dejando el 403 de AccessDeniedException intacto.
        //     .exceptionHandling(ex -> ex.authenticationEntryPoint(authenticationEntryPoint()));
        // return http.build();
        throw new UnsupportedOperationException("TODO"); // disparador Paso 2: debe armar la cadena stateless con el filtro JWT antes que UsernamePasswordAuthenticationFilter, y un AuthenticationEntryPoint que responda 401 (no 403) a requests sin token
    }

    // TODO Paso 2: entry point que responde 401 con el mismo shape de ApiError que usa
    // GlobalExceptionHandler para requests no autenticados (sin token / token invalido).
    // Escrito a mano (no via un ObjectMapper inyectado): esta app mezcla Jackson 3 (bean
    // autoconfigurado por Spring Boot 4, usado por los @RestController) con Jackson 2
    // (traido transitivamente por jjwt-jackson) -- ningun tipo ObjectMapper concreto tiene
    // bean garantizado para inyectar aca sin acoplar este filtro a cual de los dos gane el
    // classpath. El shape sigue siendo el mismo que ApiError: mismos campos, mismo formato
    // ISO-8601 para el timestamp (Instant.toString()).
    // private AuthenticationEntryPoint authenticationEntryPoint() {
    //     return (request, response, authException) -> {
    //         response.setStatus(401);
    //         response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    //         response.setCharacterEncoding("UTF-8");
    //         String body = "{\"timestamp\":\"" + Instant.now() + "\",\"status\":401,\"error\":\"Unauthorized\","
    //                 + "\"message\":\"No autenticado: se requiere un token valido\",\"detalles\":[]}";
    //         response.getWriter().write(body);
    //     };
    // }
}
