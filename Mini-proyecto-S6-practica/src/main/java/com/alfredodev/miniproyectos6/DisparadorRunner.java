package com.alfredodev.miniproyectos6;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.alfredodev.miniproyectos6.cliente.BuroCreditoClient;
import com.alfredodev.miniproyectos6.cliente.BuroCreditoSimuladoClient;
import com.alfredodev.miniproyectos6.controller.FraudeController;
import com.alfredodev.miniproyectos6.dto.EvaluacionFraudeResponse;
import com.alfredodev.miniproyectos6.dto.ScoreCrediticioResponse;
import com.alfredodev.miniproyectos6.dto.TransaccionRequest;
import com.alfredodev.miniproyectos6.exception.ApiError;
import com.alfredodev.miniproyectos6.exception.BuroCreditoNoDisponibleException;
import com.alfredodev.miniproyectos6.exception.GlobalExceptionHandler;
import com.alfredodev.miniproyectos6.modelo.Transaccion;
import com.alfredodev.miniproyectos6.motor.MotorValidacion;
import com.alfredodev.miniproyectos6.reglas.ReglasFraude;
import com.alfredodev.miniproyectos6.service.BuroCreditoService;
import com.alfredodev.miniproyectos6.service.FraudeService;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;

/**
 * Disparador: ejercita en Java directo, paso a paso, lo que vas completando en el
 * resto del proyecto. NO corre con `mvn test` ni con `mvn spring-boot:run` normal
 * (el profile "disparador" no está activo por defecto) — solo con:
 *
 * <pre>
 * docker compose up -d
 * mvn spring-boot:run -Dspring-boot.run.profiles=disparador
 * </pre>
 *
 * Arranca con PASO 1 activo. Los pasos siguientes están comentados con un TODO
 * arriba indicando cuándo descomentarlos (ver README, sección "Disparador").
 */
@Component
@Profile("disparador")
public class DisparadorRunner implements CommandLineRunner {

    private final BuroCreditoService buroCreditoService;
    private final FraudeService fraudeService;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public DisparadorRunner(BuroCreditoService buroCreditoService, FraudeService fraudeService,
            CircuitBreakerRegistry circuitBreakerRegistry) {
        this.buroCreditoService = buroCreditoService;
        this.fraudeService = fraudeService;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @Override
    public void run(String... args) throws Exception {

        // ===== PASO 1: Modelo y motor de reglas =====
        System.out.println("===== PASO 1: Modelo y motor de reglas =====");
        MotorValidacion motor = new MotorValidacion(
                List.of(ReglasFraude.montoSobreLimite(), ReglasFraude.paisBloqueado(), ReglasFraude.horarioInusual()));

        Transaccion txNormal = new Transaccion(500.0, "PEN", LocalDateTime.of(2026, 3, 10, 12, 0), "cliente-1", "WEB");
        Transaccion txMontoAlto = new Transaccion(15_000.0, "PEN", LocalDateTime.of(2026, 3, 10, 12, 0), "cliente-2",
                "WEB");
        Transaccion txPaisBloqueado = new Transaccion(500.0, "PRK", LocalDateTime.of(2026, 3, 10, 12, 0), "cliente-3",
                "WEB");
        Transaccion txMadrugada = new Transaccion(500.0, "PEN", LocalDateTime.of(2026, 3, 10, 2, 30), "cliente-4",
                "WEB");

        System.out.println("tx normal             -> " + motor.evaluar(txNormal));
        System.out.println("tx monto sobre limite -> " + motor.evaluar(txMontoAlto));
        System.out.println("tx pais bloqueado     -> " + motor.evaluar(txPaisBloqueado));
        System.out.println("tx horario inusual    -> " + motor.evaluar(txMadrugada));
        System.out.println("===== FIN PASO 1 =====");

        // TODO: descomentá este bloque completo cuando termines el Paso 3 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 2: BuroCreditoSimuladoClient (~35% de fallos) =====");
        BuroCreditoClient clienteDirecto = new BuroCreditoSimuladoClient();
        int exitos = 0;
        int fallos = 0;
        for (int i = 1; i <= 10; i++) {
            try {
                ScoreCrediticioResponse resp = clienteDirecto.consultar("dni-" + i);
                exitos++;
                System.out.println("intento " + i + " -> OK    score=" + resp.score() + " nivelRiesgo=" + resp.nivelRiesgo());
            } catch (BuroCreditoNoDisponibleException e) {
                fallos++;
                System.out.println("intento " + i + " -> FALLO " + e.getMessage());
            }
        }
        System.out.println("resumen: " + exitos + " exitos, " + fallos + " fallos sobre 10 intentos");
        System.out.println("===== FIN PASO 2 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 4 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 3: BuroCreditoService (cache + circuit breaker + retry + rate limiter) =====");
        // Ojo: si la 1ra consulta cae en el fallback (el cliente simulado fallo/reintento
        // agotado), esa respuesta NO queda cacheada (el fallback se resuelve fuera del
        // join point que @Cacheable cachea) — recien la consulta que devuelve una
        // respuesta EXTERNA exitosa se cachea. Por eso hacemos 3 llamadas: la 3ra es la
        // que deberia mostrar de forma confiable un cache hit real (mismo valor, mucho mas rapido).
        long inicio1 = System.currentTimeMillis();
        ScoreCrediticioResponse primera = buroCreditoService.consultarScore("11111111");
        long duracion1 = System.currentTimeMillis() - inicio1;
        System.out.println("1ra consulta dni=11111111 -> " + primera + " (" + duracion1 + " ms)");

        long inicio2 = System.currentTimeMillis();
        ScoreCrediticioResponse segunda = buroCreditoService.consultarScore("11111111");
        long duracion2 = System.currentTimeMillis() - inicio2;
        System.out.println("2da consulta dni=11111111 -> " + segunda + " (" + duracion2 + " ms)");

        long inicio3 = System.currentTimeMillis();
        ScoreCrediticioResponse tercera = buroCreditoService.consultarScore("11111111");
        long duracion3 = System.currentTimeMillis() - inicio3;
        System.out.println("3ra consulta dni=11111111 -> " + tercera + " (" + duracion3 + " ms)");

        System.out.println("-- 15 consultas con DNIs distintos (sin cache) para observar el circuit breaker --");
        for (int i = 1; i <= 15; i++) {
            ScoreCrediticioResponse resp = buroCreditoService.consultarScore("dni-cb-" + i);
            System.out.println("consulta " + i + " -> fuente=" + resp.fuente() + " nivelRiesgo=" + resp.nivelRiesgo()
                    + " score=" + resp.score());
        }
        CircuitBreaker cb = circuitBreakerRegistry.circuitBreaker("buroCredito");
        System.out.println("estado circuit breaker 'buroCredito' -> " + cb.getState());
        System.out.println("tasa de fallos -> " + cb.getMetrics().getFailureRate() + "%");
        System.out.println("===== FIN PASO 3 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 5 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 4: FraudeService (motor de reglas + buro de credito) =====");
        var reqAprobada = new TransaccionRequest("22222222", 100.0, "PEN", LocalDateTime.of(2026, 3, 10, 12, 0),
                "cliente-5", "WEB");
        var reqRechazadaPorRegla = new TransaccionRequest("33333333", 15_000.0, "PEN",
                LocalDateTime.of(2026, 3, 10, 12, 0), "cliente-6", "WEB");
        var reqPaisBloqueado = new TransaccionRequest("44444444", 500.0, "PRK", LocalDateTime.of(2026, 3, 10, 12, 0),
                "cliente-7", "WEB");

        System.out.println("caso normal         -> " + fraudeService.evaluar(reqAprobada));
        System.out.println("caso monto excesivo -> " + fraudeService.evaluar(reqRechazadaPorRegla));
        System.out.println("caso pais bloqueado -> " + fraudeService.evaluar(reqPaisBloqueado));
        System.out.println("===== FIN PASO 4 =====");
        */

        // TODO: descomentá este bloque completo cuando termines el Paso 6 (ver README)
        /*
        System.out.println();
        System.out.println("===== PASO 5: FraudeController + manejo de errores =====");
        FraudeController controller = new FraudeController(fraudeService, buroCreditoService);
        var reqController = new TransaccionRequest("55555555", 250.0, "PEN", LocalDateTime.of(2026, 3, 10, 12, 0),
                "cliente-8", "WEB");
        ResponseEntity<EvaluacionFraudeResponse> respEvaluar = controller.evaluar(reqController);
        System.out.println("POST /api/fraude/evaluar -> status=" + respEvaluar.getStatusCode() + " body="
                + respEvaluar.getBody());

        ResponseEntity<ScoreCrediticioResponse> respScore = controller.consultarScore("55555555");
        System.out.println(
                "GET /api/buro-credito/55555555 -> status=" + respScore.getStatusCode() + " body=" + respScore.getBody());

        BuroCreditoNoDisponibleException excepcion = new BuroCreditoNoDisponibleException("simulado: buro caido");
        System.out.println("BuroCreditoNoDisponibleException.getMessage() -> " + excepcion.getMessage());

        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        ResponseEntity<ApiError> respError = handler.manejarGenerico(new RuntimeException("boom interno"));
        System.out.println("GlobalExceptionHandler.manejarGenerico -> status=" + respError.getStatusCode() + " body="
                + respError.getBody());
        System.out.println("===== FIN PASO 5 =====");
        */
    }
}
