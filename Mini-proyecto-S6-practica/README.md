# Práctica — Semana 6 (Resilience4j + Redis: APIs externas resilientes)

Mini-proyecto integrador de la semana 6: un buró de crédito simulado (inestable a
propósito) consumido de forma resiliente, conectado al motor de reglas de fraude
de la Semana 3 para decidir si una transacción se aprueba, se rechaza o va a
revisión manual.
Todos los archivos tienen comentarios `TODO` en vez de la solución.
Si te trabás, mirá `../Mini-proyecto-S6` (mismo tema ya resuelto).

Después de cada paso corré:

```
mvn compile
```

Para correrlo:

```bash
docker compose up -d          # Redis en localhost:6380
mvn spring-boot:run
```

- `GET /api/buro-credito/{dni}` — consulta el score con cache + resiliencia.
- `POST /api/fraude/evaluar` — corre el motor de reglas (Semana 3) + el buró de
  crédito y devuelve una decisión (`APROBADA` / `RECHAZADA` / `REVISION_MANUAL`).

> Nota técnica del `pom.xml`: usa `resilience4j-spring-boot4` (no `-spring-boot3`,
> incompatible con el `spring-boot-starter-parent` 4.x de este proyecto) y agrega
> `org.aspectj:aspectjweaver` explícitamente. Sin ese jar en el classpath, Spring
> Boot no teje las anotaciones `@CircuitBreaker`/`@Retry`/`@RateLimiter` (quedan
> como no-ops silenciosos) — solo `@Cacheable` seguiría andando, porque esa usa el
> proxy nativo de Spring, no AspectJ. Ya viene resuelto en este `pom.xml`, no hace
> falta tocar nada.

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner.run` arranca con **solo el bloque `PASO 1` activo**. Los
bloques `PASO 2` a `PASO 5` están comentados enteros (`/* ... */`), cada uno
con un `TODO` arriba que dice cuándo descomentarlo. A diferencia de un `main()`
plano, este es un `@Component` con `@Profile("disparador")` — no corre con
`mvn test` ni con `mvn spring-boot:run` normal, solo con:

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

Necesita Redis levantado porque `BuroCreditoService.consultarScore` cachea
contra Redis real (`@Cacheable`) y el `CircuitBreakerRegistry` que imprime el
estado del circuito en el PASO 3 vive en el contexto de Spring — no hay forma
de ejercitar esta parte con un `main()` de Java puro como en semanas
anteriores. Corré el comando de arriba después de cada paso para comparar tu
output contra la "Salida esperada" de esa sección del README.

Hasta que termines el Paso 2 (`MotorValidacion`/`ReglasFraude`), el PASO 1 va a
explotar con `UnsupportedOperationException` al arrancar — es lo esperado, la
idea es que arranques ahí. Las "Salida esperada" de los bloques PASO 2 a PASO 5
son una corrida real capturada contra Redis (`docker compose up -d`, puerto
6380) con Circuit Breaker/Retry/RateLimiter reales — no estimadas leyendo
código. Como el cliente simulado falla con probabilidad aleatoria (~35%), los
números exactos (qué intento falla, qué scores salen, si el circuito llega a
abrirse en tu corrida particular) van a variar respecto al ejemplo; el patrón
sí es estable y está explicado en la nota de cada paso.

## Orden sugerido

### 1. `modelo/Transaccion.java`, `dto/*.java` — records planos (ya completo)
**Propósito:** el objeto de dominio sobre el que corren las reglas de fraude
(portado de la Semana 3), y los DTOs de entrada/salida de la API. Como son
records sin lógica, no hay nada que implementar — arrancá leyéndolos para
entender el modelo antes de tocar el resto.
**Archivos:** `modelo/Transaccion.java`, `dto/TransaccionRequest.java`,
`dto/ScoreCrediticioResponse.java`, `dto/EvaluacionFraudeResponse.java`
- [ ] Entiendo qué campo de `Transaccion` usa cada regla de fraude
- [ ] Entiendo por qué `ScoreCrediticioResponse` implementa `Serializable`
      (Spring Cache/Redis necesita serializar el valor cacheado)

### 2. `motor/RegistroRegla.java` (ya completo), `motor/MotorValidacion.java`, `reglas/ReglasFraude.java` — motor de reglas reusado de la Semana 3
**Propósito:** practicar de nuevo la composición de `Predicate<Transaccion>`
de la Semana 3 antes de conectarla a algo nuevo (una API externa resiliente).
Es el mismo motor, sin el velocity check (necesita historial fuera de alcance acá).
**Archivos:** `motor/MotorValidacion.java`, `reglas/ReglasFraude.java`,
`motor/RegistroRegla.java`
- [ ] `MotorValidacion.evaluar` — filtra las reglas que disparan y mapea a su nombre
- [ ] `ReglasFraude.montoSobreLimite` — `monto > LIMITE_DIARIO`
- [ ] `ReglasFraude.paisBloqueado` — país en `PAISES_BLOQUEADOS`
- [ ] `ReglasFraude.horarioInusual` — madrugada 00:00–05:00

**Salida esperada** (bloque `PASO 1`, ya activo en `DisparadorRunner.java`):
```
===== PASO 1: Modelo y motor de reglas =====
tx normal             -> []
tx monto sobre limite -> [MONTO_SOBRE_LIMITE]
tx pais bloqueado     -> [PAIS_BLOQUEADO]
tx horario inusual    -> [HORARIO_INUSUAL]
===== FIN PASO 1 =====
```
Hasta que completes estos tres TODOs, correr el disparador (`mvn spring-boot:run
-Dspring-boot.run.profiles=disparador`) va a explotar con
`UnsupportedOperationException` — es lo esperado, arrancá por acá.

### 3. `cliente/BuroCreditoClient.java` (interfaz, ya completa), `cliente/BuroCreditoSimuladoClient.java` — DIP + falla simulada
**Propósito:** `BuroCreditoService` va a depender de la interfaz, no de esta
implementación concreta — eso permite mockear el proveedor externo en tests y,
el día que haya un proveedor real, cambiarlo sin tocar el service (Dependency
Inversion Principle). Esta implementación simula un proveedor inestable
(~35% de fallos) para poder ejercitar Circuit Breaker/Retry/Rate Limiter sin
depender de una API de terceros real.
**Archivos:** `cliente/BuroCreditoSimuladoClient.java`, `cliente/BuroCreditoClient.java`
- [ ] `simularLatenciaDeRed` — `Thread.sleep` con latencia aleatoria 50-250ms
- [ ] `consultar` — ~35% de probabilidad de lanzar `BuroCreditoNoDisponibleException`;
      si no falla, genera un score aleatorio 300-850 y deriva el nivel de riesgo
- [ ] Descomentar el bloque `PASO 2` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 2`, tras descomentarlo — corrida real contra
Redis, `docker compose up -d`):
```
===== PASO 2: BuroCreditoSimuladoClient (~35% de fallos) =====
intento 1 -> OK    score=403 nivelRiesgo=ALTO
intento 2 -> OK    score=540 nivelRiesgo=MEDIO
intento 3 -> FALLO Timeout consultando el buro de credito para dni-3
intento 4 -> OK    score=674 nivelRiesgo=MEDIO
intento 5 -> OK    score=721 nivelRiesgo=BAJO
intento 6 -> OK    score=723 nivelRiesgo=BAJO
intento 7 -> FALLO Timeout consultando el buro de credito para dni-7
intento 8 -> OK    score=595 nivelRiesgo=MEDIO
intento 9 -> OK    score=779 nivelRiesgo=BAJO
intento 10 -> FALLO Timeout consultando el buro de credito para dni-10
resumen: 7 exitos, 3 fallos sobre 10 intentos
===== FIN PASO 2 =====
```
> Nota: `PROBABILIDAD_DE_FALLO` es aleatoria (`ThreadLocalRandom`) — el número
> exacto de fallos y los scores van a variar en cada corrida tuya. Lo que no
> varía es el patrón: ~1 de cada 3 intentos debería fallar con
> `BuroCreditoNoDisponibleException`, y los que no fallan traen un score 300-850
> con `nivelRiesgo` coherente (`ALTO` si `<500`, `MEDIO` si `<700`, si no `BAJO`).

### 4. `service/BuroCreditoService.java` — pipeline de resiliencia (el corazón de la semana)
**Propósito:** el patrón estándar para consumir una API de terceros inestable en
banca/fintech. Las anotaciones (`@Cacheable`, `@CircuitBreaker`, `@Retry`,
`@RateLimiter`) son configuración declarativa de Resilience4j — no hay que
tocarlas ni entender su implementación interna, solo completar el cuerpo del
método que envuelven.
**Archivos:** `service/BuroCreditoService.java`, `cliente/BuroCreditoClient.java`
- [ ] `consultarScore` — delega en `buroCreditoClient.consultar(dni)` (una línea;
      toda la resiliencia vive en las anotaciones, no en el cuerpo)
- [ ] `scoreDeContingencia` (fallback, firma obligatoria `(String, Throwable)`) —
      devuelve `ScoreCrediticioResponse.deContingencia(dni)`: score degradado con
      `nivelRiesgo=ALTO` (mejor un falso rechazo que aprobar a ciegas)
- [ ] Descomentar el bloque `PASO 3` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo — corrida real contra
Redis, con el Circuit Breaker abriéndose de verdad):
```
===== PASO 3: BuroCreditoService (cache + circuit breaker + retry + rate limiter) =====
1ra consulta dni=11111111 -> ScoreCrediticioResponse[dni=11111111, score=538, nivelRiesgo=MEDIO, fuente=EXTERNA] (1309 ms)
2da consulta dni=11111111 -> ScoreCrediticioResponse[dni=11111111, score=538, nivelRiesgo=MEDIO, fuente=EXTERNA] (18 ms)
3ra consulta dni=11111111 -> ScoreCrediticioResponse[dni=11111111, score=538, nivelRiesgo=MEDIO, fuente=EXTERNA] (7 ms)
-- 15 consultas con DNIs distintos (sin cache) para observar el circuit breaker --
consulta 1 -> fuente=EXTERNA nivelRiesgo=BAJO score=801
consulta 2 -> fuente=EXTERNA nivelRiesgo=BAJO score=815
consulta 3 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 4 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 5 -> fuente=EXTERNA nivelRiesgo=ALTO score=472
consulta 6 -> fuente=EXTERNA nivelRiesgo=MEDIO score=643
consulta 7 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 8 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 9 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 10 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 11 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 12 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 13 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 14 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
consulta 15 -> fuente=FALLBACK nivelRiesgo=ALTO score=0
estado circuit breaker 'buroCredito' -> OPEN
tasa de fallos -> 50.0%
===== FIN PASO 3 =====
```
> Nota sobre esta corrida real: la 1ra consulta a `11111111` demoró 1309ms
> (latencia simulada de red, quizás con algún retry de por medio) y devolvió
> una respuesta `EXTERNA` real. La 2da y la 3ra, sobre el mismo DNI, devolvieron
> **el mismo valor exacto** en 18ms y 7ms — eso es `@Cacheable` sirviendo desde
> Redis sin volver a tocar el cliente. Ojo con un detalle real que descubrimos
> corriendo esto: si la 1ra consulta hubiera caído al fallback del Circuit
> Breaker (porque el cliente simulado falló y se agotaron los reintentos), esa
> respuesta de fallback **no queda cacheada** — recién la primera respuesta
> `EXTERNA` exitosa se cachea. Por eso el disparador hace 3 llamadas al mismo
> DNI en vez de 2: para mostrar un cache hit confiable sin depender de que la
> 1ra le pegue justo a una respuesta exitosa. En las 15 consultas con DNIs
> distintos (sin cache), varias fallaron seguidas y el `sliding-window-size: 10`
> + `failure-rate-threshold: 50` de `application.yml` hizo que el circuito
> pasara a **OPEN**: a partir de ahí, las llamadas siguientes ni siquiera
> intentan llegar al cliente simulado — cortan directo al fallback
> (`fuente=FALLBACK`), que es el comportamiento esperado de un circuit breaker
> abierto (falla rápido en vez de seguir golpeando un proveedor caído). Los
> números concretos varían entre corridas por el fallo aleatorio del cliente
> simulado, pero el patrón (cache evita la 2da/3ra llamada; suficientes fallos
> abren el circuito; una vez abierto, todo cae a FALLBACK) es el que tenés que
> ver vos también.

### 5. `service/FraudeService.java` — combina motor de reglas + buró de crédito
**Propósito:** conecta el motor de reglas en memoria de la Semana 3 (sin
dependencias externas) con el buró de crédito resiliente de esta semana, para
llegar a una decisión final de negocio.
**Archivos:** `service/FraudeService.java`
- [ ] `evaluar` — arma el `Transaccion` desde el request, corre
      `motorValidacion.evaluar`, consulta `buroCreditoService.consultarScore` y
      arma el `EvaluacionFraudeResponse` con la decisión
- [ ] `decidir` — `RECHAZADA` si hay reglas disparadas; si no, `REVISION_MANUAL`
      si `nivelRiesgo` es `ALTO` (incluye el caso fallback); si no, `APROBADA`
- [ ] Descomentar el bloque `PASO 4` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 4`, tras descomentarlo):
```
===== PASO 4: FraudeService (motor de reglas + buro de credito) =====
caso normal         -> EvaluacionFraudeResponse[decision=REVISION_MANUAL, reglasDisparadas=[], scoreCrediticio=ScoreCrediticioResponse[dni=22222222, score=0, nivelRiesgo=ALTO, fuente=FALLBACK]]
caso monto excesivo -> EvaluacionFraudeResponse[decision=RECHAZADA, reglasDisparadas=[MONTO_SOBRE_LIMITE], scoreCrediticio=ScoreCrediticioResponse[dni=33333333, score=0, nivelRiesgo=ALTO, fuente=FALLBACK]]
caso pais bloqueado -> EvaluacionFraudeResponse[decision=RECHAZADA, reglasDisparadas=[PAIS_BLOQUEADO], scoreCrediticio=ScoreCrediticioResponse[dni=44444444, score=0, nivelRiesgo=ALTO, fuente=FALLBACK]]
===== FIN PASO 4 =====
```
> Nota: en esta corrida el circuit breaker seguía `OPEN` (heredado del PASO 3,
> que corre justo antes), así que los 3 casos cayeron a `FALLBACK`/`ALTO` — por
> eso "caso normal" da `REVISION_MANUAL` en vez de `APROBADA`. Eso es
> justamente lo que tenés que ver: el buró caído no bloquea el pipeline, lo
> degrada a revisión manual. La lógica de negocio (`RECHAZADA` si hay reglas
> disparadas, sin importar el score) se mantiene igual en "caso monto excesivo"
> y "caso pais bloqueado". Si corrés el disparador de nuevo más tarde (con el
> circuito ya cerrado, `wait-duration-in-open-state: 5s`), "caso normal" puede
> darte `APROBADA` en vez de `REVISION_MANUAL` según el score real que
> devuelva el cliente simulado esa vez.

### 6. `controller/FraudeController.java` + `exception/BuroCreditoNoDisponibleException.java` + `exception/GlobalExceptionHandler.java`
**Propósito:** exponer los dos endpoints REST y centralizar el manejo de
errores, igual que en semanas anteriores — el controller solo orquesta HTTP,
sin lógica de negocio.
**Archivos:** `controller/FraudeController.java`,
`exception/BuroCreditoNoDisponibleException.java`,
`exception/GlobalExceptionHandler.java`
- [ ] `POST /api/fraude/evaluar` — delega en `fraudeService.evaluar`
- [ ] `GET /api/buro-credito/{dni}` — delega en `buroCreditoService.consultarScore`
- [ ] `BuroCreditoNoDisponibleException` — pasa el mensaje a `super(...)`
- [ ] `GlobalExceptionHandler.manejarValidacion` — 400 con detalles de campo
- [ ] `GlobalExceptionHandler.manejarGenerico` — 500 con mensaje genérico
- [ ] Descomentar el bloque `PASO 5` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 5`, tras descomentarlo):
```
===== PASO 5: FraudeController + manejo de errores =====
POST /api/fraude/evaluar -> status=200 OK body=EvaluacionFraudeResponse[decision=REVISION_MANUAL, reglasDisparadas=[], scoreCrediticio=ScoreCrediticioResponse[dni=55555555, score=0, nivelRiesgo=ALTO, fuente=FALLBACK]]
GET /api/buro-credito/55555555 -> status=200 OK body=ScoreCrediticioResponse[dni=55555555, score=0, nivelRiesgo=ALTO, fuente=FALLBACK]
BuroCreditoNoDisponibleException.getMessage() -> simulado: buro caido
GlobalExceptionHandler.manejarGenerico -> status=500 INTERNAL_SERVER_ERROR body=ApiError[timestamp=2026-09-29T20:27:46.732983400Z, status=500, error=Internal Server Error, message=Ocurrio un error inesperado, detalles=[]]
===== FIN PASO 5 =====
```
> Nota: `manejarValidacion` no lo ejercita el disparador — necesita una
> violación real de `@Valid` sobre un `TransaccionRequest` armado a mano
> vía HTTP (lo vas a ver andar cuando pruebes el endpoint con datos
> inválidos, por ejemplo `curl` o Postman, mandando `monto` negativo o `dni`
> vacío). `manejarGenerico` sí se ejercita directo, invocándolo con una
> excepción cualquiera: siempre debe devolver 500 con el mensaje genérico
> `"Ocurrio un error inesperado"`, nunca el mensaje real de la excepción.

### 7. Tests (`FraudeServiceTest`, `BuroCreditoServiceIT`) — ya completos
**Propósito:** verificar el trabajo de los pasos anteriores. No hace falta
tocarlos, pero correrlos (una vez implementado todo) confirma que el pipeline
funciona de punta a punta.
**Archivos:** `src/test/java/.../service/FraudeServiceTest.java`,
`src/test/java/.../service/BuroCreditoServiceIT.java`
- [ ] `FraudeServiceTest` — unitario con Mockito: valida la lógica de decisión
      sin red ni Spring
- [ ] `BuroCreditoServiceIT` — integración real con **Testcontainers**
      (`redis:7-alpine`): confirma que el cache evita una segunda llamada para
      el mismo DNI, y que el Circuit Breaker cae al fallback cuando el cliente
      simulado siempre falla (requiere Docker)

## Checklist de cierre

- [ ] Entiendo el orden del pipeline: cache → circuit breaker → retry → rate
      limiter → fallback
- [ ] Sé por qué el cliente externo se inyecta como interfaz (DIP), no como
      clase concreta
- [ ] Puedo explicar cuándo se abre un circuit breaker y qué pasa mientras
      está abierto
- [ ] Probé el pipeline completo con Testcontainers, no solo con mocks
