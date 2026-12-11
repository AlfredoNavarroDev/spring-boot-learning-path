package com.alfredodev.semana02practica.component;

import com.alfredodev.semana02practica.service.NotificacionService;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.stereotype.Component;

// Ciclo de vida de un bean singleton:
//   1. Constructor     -> Spring instancia y cablea dependencias.
//   2. @PostConstruct  -> corre DESPUÉS de inyectar todo (validar init, abrir recursos).
//   3. Uso normal.
//   4. @PreDestroy     -> corre al cerrar el ApplicationContext (liberar recursos).
// Equivalente a onModuleInit() / onModuleDestroy() de NestJS.
@Component
public class CicloVidaDemo {

    // TODO (Paso 7): inyectá NotificacionService por constructor (private final) [disparador: no depende de ningún bloque PASO — corre solo, al arrancar/cerrar el contexto]
    //   y agregá 3 métodos con sus logs:
    //   1. Constructor que loguea  "[CICLO DE VIDA] 1) Constructor: dependencias cableadas"
    //   2. @PostConstruct que loguea "[CICLO DE VIDA] 2) @PostConstruct: bean listo"
    //   3. @PreDestroy que loguea   "[CICLO DE VIDA] 4) @PreDestroy: liberando recursos"
    private final NotificacionService notificacionService;

    public CicloVidaDemo(NotificacionService notificacionService) {
        this.notificacionService = notificacionService;
        // TODO (Paso 7): loguear "[CICLO DE VIDA] 1) Constructor: dependencias cableadas" [disparador: se ve en consola ANTES de "Started ... Application"]
    }

    @PostConstruct
    public void init() {
        // TODO (Paso 7): loguear "[CICLO DE VIDA] 2) @PostConstruct: bean listo" [disparador: se ve en consola ANTES de "Started ... Application"]
    }

    @PreDestroy
    public void destroy() {
        // TODO (Paso 7): loguear "[CICLO DE VIDA] 4) @PreDestroy: liberando recursos" [disparador: se ve al final, cuando ctx.close() corre dentro del runner]
    }
}
