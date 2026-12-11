# Práctica — Semana 2 (Spring Core: IoC, DI, beans)

Ejercicio para completar a mano: `@Component`/`@Service`/`@Repository`, inyección
por constructor, `@Configuration` + `@Bean` para clases externas, `@Value` para
config externa, `@Profile` y el ciclo de vida de un bean singleton
(`@PostConstruct`/`@PreDestroy`). Todos los archivos tienen comentarios `TODO`
en vez de la solución. Si te trabás, mirá `../semana02-practica` (mismo tema ya
resuelto).

Después de cada paso corré:

```
mvn compile
```

Cuando termines, corré `mvn spring-boot:run` para ver el flujo completo.

## Disparador (`Semana02PracticaApplication.java`)

El `@Bean CommandLineRunner disparador(...)`, anotado `@Profile("disparador")`,
arranca con **solo el bloque `PASO 2` activo**. Los bloques `PASO 3`,
`PASO 4-5`, `PASO 6`, `PASO 7` y `PASO 8` están comentados enteros
(`/* ... */`), cada uno con un `TODO` arriba que dice cuándo descomentarlo.
No corre en `mvn test` ni en `mvn spring-boot:run` sin perfil — solo con:

```
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

Para que el bloque `PASO 8` (perfiles) muestre un `EntornoConfig` real,
combiná el perfil `disparador` con `dev` o `prod` (los perfiles se pueden
combinar separados por coma, y ninguno depende del otro):

```
mvn spring-boot:run -Dspring-boot.run.profiles=dev,disparador
```

**Ojo con el orden real de ejecución:** `AppConfig` (Paso 6) define
`@Bean clock()` y `@Bean precioFormatter(...)` **sin** `@Profile`, así que
Spring los instancia SIEMPRE al arrancar el `ApplicationContext` — antes de
que el disparador llegue a correr, sin importar qué perfil esté activo ni
qué bloque `PASO` esté comentado. Mientras el Paso 6 no esté implementado,
el contexto ni siquiera termina de levantar (falla con
`UnsupportedOperationException` en `AppConfig.clock()` antes de llegar al
runner). Por eso, para los Pasos 2 a 5, verificá solo con `mvn compile`
(como ya dice este README); recién al terminar el Paso 6 vas a poder correr
`-Dspring-boot.run.profiles=disparador` y vas a ver de una los bloques
`PASO 2` a `PASO 6` juntos (para entonces ya deberían estar descomentados).

## Orden sugerido

### 1. `entity/Producto.java` y `dto/ProductoStockDto.java` — records planos (ya completo)
**Propósito:** el dato base, sin lógica de Spring — para no distraerte del objetivo real de la semana (DI).
**Archivos:** `entity/Producto.java`, `dto/ProductoStockDto.java`, `config/EntornoConfig.java`
- [ ] (nada que hacer acá, ya completo)

### 2. `repository/ProductoRepository.java` — `@Repository`
**Propósito:** practicar el estereotipo de capa de datos y devolver una colección poblada.
**Archivos:** `repository/ProductoRepository.java`
- [ ] Lista en memoria con 5 productos (`Laptop HP` 3/3200, `Monitor Dell` 12/890, `Teclado Mecánico` 2/250, `Mouse Inalámbrico` 0/45, `Hub USB-C` 7/120)
- [ ] `buscarPorNombre(String)` — stream + `equalsIgnoreCase`, `null` si no existe
- [ ] `listarTodos()`
- [ ] El bloque `PASO 2` en `Semana02PracticaApplication.java` ya está activo — no hace falta descomentar nada, solo correrlo (ver caveat del disparador arriba: recién anda a partir de que termines el Paso 6)

**Salida esperada** (bloque `PASO 2`, ya activo en el disparador):
```
Productos en repo: [Producto[nombre=Laptop HP, stock=3, precio=3200.0], Producto[nombre=Monitor Dell, stock=12, precio=890.0], Producto[nombre=Teclado Mecánico, stock=2, precio=250.0], Producto[nombre=Mouse Inalámbrico, stock=0, precio=45.0], Producto[nombre=Hub USB-C, stock=7, precio=120.0]]
```

### 3. `service/NotificacionService.java` y `service/ProductoService.java` — `@Service` + inyección por constructor
**Propósito:** practicar inyección por constructor (sin `@Autowired`) y delegación a la capa de datos.
**Archivos:** `service/NotificacionService.java`, `service/ProductoService.java`
- [ ] `NotificacionService.enviarAlerta(String)` — imprime `[NOTIFICACIÓN]`
- [ ] `ProductoService.buscarPorNombre`/`listarTodos` — delegan al repository (el constructor ya está armado)
- [ ] Descomentar el bloque `PASO 3` en `Semana02PracticaApplication.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo):
```
Cantidad de productos: 5
```

### 4. `component/StockValidator.java` — `@Component` genérico
**Propósito:** practicar cuándo usar `@Component` en vez de `@Service`/`@Repository`.
**Archivos:** `component/StockValidator.java`
- [ ] `estaBajo(Producto, int umbral)` → `stock() <= umbral`
- [ ] `noExiste(Producto)` → `producto == null`
- [ ] (el bloque del disparador para este paso es `PASO 4-5`, más abajo — `StockValidator` no imprime nada por sí solo)

### 5. `service/InventarioService.java` — orquestador con 3 dependencias inyectadas
**Propósito:** practicar inyección de múltiples dependencias + `@Value` en el mismo constructor.
**Archivos:** `service/InventarioService.java`
- [ ] `revisarStock(nombre, umbral)` — busca, valida y devuelve `ProductoStockDto` con estado `NO ENCONTRADO`/`ALERTA`/`OK`, disparando alerta en los dos primeros casos
- [ ] Sobrecarga `revisarStock(nombre)` — usa el umbral por defecto inyectado
- [ ] Descomentar el bloque `PASO 4-5` en `Semana02PracticaApplication.java` (junto con el Paso 4 de `StockValidator`)

**Salida esperada** (bloque `PASO 4-5`, tras descomentarlo):
```
[NOTIFICACIÓN]: Producto Laptop HP esta bajo.
ProductoStockDto[nombre=Laptop HP, stock=3, estado=ALERTA]
[NOTIFICACIÓN]: Producto Impresora no encontrado.
ProductoStockDto[nombre=Impresora, stock=0, estado=NO ENCONTRADO]
```

### 6. `config/AppConfig.java` y `util/PrecioFormatter.java` — `@Configuration` + `@Bean`
**Propósito:** practicar cuándo usar `@Bean` en vez de `@Component` (clases externas o que necesitan parámetros de construcción).
**Archivos:** `config/AppConfig.java`, `util/PrecioFormatter.java`
- [ ] `@Bean clock()` → `Clock.systemDefaultZone()`
- [ ] `@Bean precioFormatter(...)` — recibe `inventario.moneda.language`/`.country` por `@Value` y construye el `Locale`
- [ ] `PrecioFormatter.formatear(double)` — formato moneda con el `Locale` recibido
- [ ] Descomentar el bloque `PASO 6` en `Semana02PracticaApplication.java` — recién a partir de este paso el disparador puede arrancar (ver caveat de `AppConfig` arriba)

**Salida esperada** (bloque `PASO 6`, tras descomentarlo — la hora va a variar según cuándo corras):
```
Hora (vía Clock @Bean): 2026-09-29T20:16:04.890178Z
  Laptop HP — S/ 3,200.00
  Monitor Dell — S/ 890.00
  Teclado Mecánico — S/ 250.00
  Mouse Inalámbrico — S/ 45.00
  Hub USB-C — S/ 120.00
```

### 7. `component/CicloVidaDemo.java` — ciclo de vida del bean singleton
**Propósito:** practicar el orden constructor → `@PostConstruct` → uso → `@PreDestroy`.
**Archivos:** `component/CicloVidaDemo.java`
- [ ] Loguear en el constructor, en `@PostConstruct init()` y en `@PreDestroy destroy()` (la inyección del constructor ya está armada, solo falta el log)
- [ ] Descomentar el bloque `PASO 7` en `Semana02PracticaApplication.java`

**Salida esperada** — el constructor y `@PostConstruct` de `CicloVidaDemo` corren solos al arrancar el contexto (aparecen en la consola ANTES de la línea `Started ... Application`, no dentro de un bloque `PASO`); `@PreDestroy` corre al final, cuando el disparador cierra el contexto:
```
[CICLO DE VIDA] 1) Constructor: dependencias cableadas
[CICLO DE VIDA] 2) @PostConstruct: bean listo
...
[NOTIFICACIÓN]: Producto Laptop HP esta bajo.
Laptop HP con umbral por defecto → ALERTA
...
[CICLO DE VIDA] 4) @PreDestroy: liberando recursos
```

### 8. `config/PerfilConfig.java` — `@Profile`
**Propósito:** practicar beans condicionados al perfil activo.
**Archivos:** `config/PerfilConfig.java`
- [ ] `@Bean @Profile("dev") entornoDev()` → `new EntornoConfig("dev", "umbral estricto + datos de prueba")`
- [ ] `@Bean @Profile("prod") entornoProd()` → `new EntornoConfig("prod", "umbral relajado + datos reales")`
- [ ] Descomentar el bloque `PASO 8` en `Semana02PracticaApplication.java`

**Salida esperada** corriendo `mvn spring-boot:run -Dspring-boot.run.profiles=dev,disparador` (con `dev` solo, sin `disparador`, no vas a ver este bloque — necesitás los dos perfiles combinados):
```
Perfiles activos: dev,disparador
inventario.umbral-stock resuelto: 3
Beans @Profile: [EntornoConfig[nombre=dev, descripcion=umbral estricto + datos de prueba]]
```
Con `-Dspring-boot.run.profiles=disparador` solo (sin `dev` ni `prod`):
```
Perfiles activos: disparador
inventario.umbral-stock resuelto: 5
Beans @Profile: []
```

> Nota: toda la "Salida esperada" de este README se capturó corriendo el
> proyecto hermano ya resuelto [`../semana02-practica`](../semana02-practica)
> (mismo código, sin TODOs) — no es una estimación.

## Checklist de cierre

- [ ] `mvn compile` compila limpio
- [ ] Entiendo la diferencia entre `@Component`, `@Service` y `@Repository`
- [ ] Sé cuándo usar `@Bean` en vez de `@Component`
- [ ] Puedo inyectar configuración externa con `@Value` y activar un perfil con `@Profile`
- [ ] Entiendo el ciclo de vida de un bean singleton: constructor → `@PostConstruct` → uso → `@PreDestroy`
