package com.alfredodev.semana02practica;

import com.alfredodev.semana02practica.config.EntornoConfig;
import com.alfredodev.semana02practica.dto.ProductoStockDto;
import com.alfredodev.semana02practica.entity.Producto;
import com.alfredodev.semana02practica.repository.ProductoRepository;
import com.alfredodev.semana02practica.service.InventarioService;
import com.alfredodev.semana02practica.service.ProductoService;
import com.alfredodev.semana02practica.util.PrecioFormatter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;

import java.time.Clock;

// @SpringBootApplication = @Configuration + @ComponentScan + @EnableAutoConfiguration.
// Escanea com.alfredodev.semana02practica y todos sus subpaquetes buscando beans.
@SpringBootApplication
public class Semana02PracticaApplication {

    public static void main(String[] args) {
        SpringApplication.run(Semana02PracticaApplication.class, args);
    }

    // ============================================================
    // DISPARADOR — ejercita en Java directo lo que vas completando.
    // NO corre en `mvn test` ni en `mvn spring-boot:run` normal: solo se
    // activa con el perfil "disparador".
    //
    //   mvn spring-boot:run -Dspring-boot.run.profiles=disparador
    //
    // El bloque PASO 8 (perfiles) solo muestra un EntornoConfig si combinás
    // "disparador" con "dev" o "prod" (si no, no hay ningún @Profile activo
    // y `Beans @Profile` sale vacío — eso también es una salida válida):
    //
    //   mvn spring-boot:run -Dspring-boot.run.profiles=dev,disparador
    //
    // OJO — orden real de ejecución: AppConfig (Paso 6) define @Bean clock()
    // y precioFormatter() SIN @Profile, así que Spring los instancia SIEMPRE
    // al arrancar el ApplicationContext, sin importar el perfil activo o qué
    // bloque de acá abajo esté comentado. Mientras el Paso 6 no esté hecho,
    // el contexto ni siquiera termina de levantar (falla ANTES de llegar a
    // este runner). Por eso, hasta llegar al Paso 6, verificá con
    // `mvn compile` nomás (como dice el README); recién a partir de ahí vas
    // a poder correr `-Dspring-boot.run.profiles=disparador` y ver los
    // bloques PASO 2 a PASO 6 juntos de una.
    // ============================================================
    @Bean
    @Profile("disparador")
    CommandLineRunner disparador(ConfigurableApplicationContext ctx) {
        return args -> {

            // ===== PASO 2: repository (@Repository) =====
            ProductoRepository repo = ctx.getBean(ProductoRepository.class);
            System.out.println("Productos en repo: " + repo.listarTodos());
            // ===== FIN PASO 2 =====

            // TODO: descomentá este bloque completo cuando termines el Paso 3 (ver README)
            /*
            // ===== PASO 3: service + constructor DI (@Service) =====
            ProductoService ps = ctx.getBean(ProductoService.class);
            System.out.println("Cantidad de productos: " + ps.listarTodos().size());
            // ===== FIN PASO 3 =====
            */

            // TODO: descomentá este bloque completo cuando termines los Pasos 4-5 (ver README)
            /*
            // ===== PASO 4-5: orquestador con 3 dependencias + DTO calculado =====
            InventarioService inv = ctx.getBean(InventarioService.class);
            System.out.println(inv.revisarStock("Laptop HP", 5));
            System.out.println(inv.revisarStock("Impresora", 5));
            // ===== FIN PASO 4-5 =====
            */

            // TODO: descomentá este bloque completo cuando termines el Paso 6 (ver README)
            /*
            // ===== PASO 6: @Configuration + @Bean =====
            Clock clock = ctx.getBean(Clock.class);
            PrecioFormatter pf = ctx.getBean(PrecioFormatter.class);
            System.out.println("Hora (vía Clock @Bean): " + clock.instant());
            for (Producto p : ctx.getBean(ProductoService.class).listarTodos()) {
                System.out.println("  " + p.nombre() + " — " + pf.formatear(p.precio()));
            }
            // ===== FIN PASO 6 =====
            */

            // TODO: descomentá este bloque completo cuando termines el Paso 7 (ver README)
            /*
            // ===== PASO 7: @Value + ciclo de vida =====
            // El constructor y el @PostConstruct de CicloVidaDemo ya corrieron
            // al arrancar el contexto, ANTES de este runner (mirá el log más
            // arriba, entre "Starting..." y "Started..."). El @PreDestroy
            // corre recién cuando se cierra el contexto, al final de este método.
            ProductoStockDto dto = ctx.getBean(InventarioService.class).revisarStock("Laptop HP");
            System.out.println("Laptop HP con umbral por defecto → " + dto.estado());
            // ===== FIN PASO 7 =====
            */

            // TODO: descomentá este bloque completo cuando termines el Paso 8 (ver README)
            /*
            // ===== PASO 8: @Profile =====
            Environment env = ctx.getEnvironment();
            String[] activos = env.getActiveProfiles();
            System.out.println("Perfiles activos: " + (activos.length == 0 ? "(default)" : String.join(",", activos)));
            System.out.println("inventario.umbral-stock resuelto: " + env.getProperty("inventario.umbral-stock"));
            System.out.println("Beans @Profile: " + ctx.getBeansOfType(EntornoConfig.class).values());
            // ===== FIN PASO 8 =====
            */

            // Cerrar el contexto dispara @PreDestroy en los beans singleton (Paso 7).
            ctx.close();
        };
    }
}
