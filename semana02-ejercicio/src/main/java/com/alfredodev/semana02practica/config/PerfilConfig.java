package com.alfredodev.semana02practica.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

// @Profile condiciona la creación de un bean al perfil activo.
// Con "dev" solo se crea entornoDev(); con "prod", solo entornoProd().
// Sin ningún profile activo, no se crea ninguno de los dos.
@Configuration
public class PerfilConfig {

    // TODO (Paso 8): agregá dos @Bean, cada uno con su @Profile: [disparador: PASO 8 imprime ctx.getBeansOfType(EntornoConfig.class) — corré con -Dspring-boot.run.profiles=dev,disparador o prod,disparador para verlo poblado]
    //   - @Bean @Profile("dev")  EntornoConfig entornoDev()  -> new EntornoConfig("dev",  "umbral estricto + datos de prueba")
    //   - @Bean @Profile("prod") EntornoConfig entornoProd() -> new EntornoConfig("prod", "umbral relajado + datos reales")
    @Bean
    @Profile("dev")
    public EntornoConfig entornoDev() {
        throw new UnsupportedOperationException("TODO: implementar entornoDev()");
    }

    @Bean
    @Profile("prod")
    public EntornoConfig entornoProd() {
        throw new UnsupportedOperationException("TODO: implementar entornoProd()");
    }
}
