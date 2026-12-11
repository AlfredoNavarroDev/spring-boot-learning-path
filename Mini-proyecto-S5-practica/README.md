# Práctica — Semana 5 (Spring Data JPA + PostgreSQL)

Copia de práctica de [`../Mini-proyecto-S5`](../Mini-proyecto-S5) con el código real
reemplazado por `TODO`s. Mismo dominio (Categoria/Sede/Producto sobre PostgreSQL vía
Flyway), pensado para completar vos mismo la persistencia real y el manejo de
relaciones `LAZY` — el paralelismo casi directo de lo que ya conocés de TypeORM.
Si te trabás, la versión resuelta está en `../Mini-proyecto-S5`.

Después de cada paso corré:

```
mvn compile
```

Para correrlo:

```bash
docker compose up -d
mvn spring-boot:run
```

- API: http://localhost:8085/api/productos
- Swagger UI: http://localhost:8085/swagger-ui.html

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner` (junto a `MiniProyectoS5Application`, anotado `@Profile("disparador")`)
ejercita en Java directo, sin pasar por HTTP, lo que vas completando — en bloques por Paso,
en el mismo orden del "Orden sugerido" de abajo. Los Pasos 1 y 2 (`domain/` y `repository/`)
ya estan completos y no tienen bloque propio: se usan como setup del runner (las entidades y
los repositories que se inyectan). Arranca con **solo el bloque PASO 3 activo**. Los bloques
`PASO 4` y `PASO 5` estan comentados enteros (`/* ... */`), cada uno con un `TODO` arriba que
dice cuando descomentarlo.

No corre en `mvn test` ni en un `mvn spring-boot:run` normal (el profile no esta activo por
defecto). Para correrlo:

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

Corré esto despues de cada paso para comparar contra la "Salida esperada" de esa seccion.

## Orden sugerido

### 1. `domain/Categoria.java`, `domain/Sede.java`, `domain/Producto.java` — entidades JPA (ya completo)
**Propósito:** ver cómo se mapean relaciones `@ManyToOne` con `FetchType.LAZY` en JPA/Hibernate,
el equivalente directo del `@ManyToOne` de TypeORM. Las migraciones Flyway (`db/migration/V1-V4`)
ya están completas también — son SQL versionado, no código a completar; estudialas para ver
cómo se arman las FKs y el `UNIQUE(nombre, sede_id)` que el service va a necesitar respetar.

**Archivos:**
- [ ] `domain/Categoria.java`, `domain/Sede.java`, `domain/Producto.java`
- [ ] `src/main/resources/db/migration/V1__create_categorias.sql` .. `V4__seed_data.sql`

### 2. `repository/CategoriaRepository.java`, `repository/SedeRepository.java`, `repository/ProductoRepository.java` — Spring Data JPA (ya completo)
**Propósito:** son interfaces — Spring Data las implementa en runtime, no hay cuerpos que
completar. Estudiá cómo `existsByNombreAndSedeId` arma una query derivada del nombre del
método, cómo `@EntityGraph(attributePaths = {"categoria", "sede"})` evita el N+1 al traer
relaciones LAZY en un solo `SELECT`, y cómo `@Query` te da JPQL crudo (el equivalente al
`createQueryBuilder()` de TypeORM).

**Archivos:**
- [ ] `repository/CategoriaRepository.java`, `repository/SedeRepository.java`, `repository/ProductoRepository.java`

### 3. `exception/` — manejo de errores
**Propósito:** las excepciones de dominio (`CategoriaNoEncontradaException`,
`SedeNoEncontradaException`, `ProductoNoEncontradoException`) necesitan un mensaje útil en el
constructor. El `GlobalExceptionHandler` (`@RestControllerAdvice`) centraliza el mapeo de esas
excepciones + `MethodArgumentNotValidException` a respuestas HTTP consistentes (`ApiError`, ya
completo por ser un DTO plano).

**Archivos:**
- [ ] `exception/CategoriaNoEncontradaException.java`, `exception/SedeNoEncontradaException.java`, `exception/ProductoNoEncontradoException.java`
- [ ] `exception/GlobalExceptionHandler.java`

**Salida esperada** (bloque `PASO 3` del disparador, ya activo desde el principio):
```
===== PASO 3: excepciones de dominio + GlobalExceptionHandler =====
CategoriaNoEncontradaException(99).getMessage() -> No se encontro la categoria con id 99
SedeNoEncontradaException(88).getMessage() -> No se encontro la sede con id 88
ProductoNoEncontradoException(77).getMessage() -> No se encontro el producto con id 77
manejarNoEncontrado(exProducto) -> status=404 NOT_FOUND body=ApiError[timestamp=..., status=404, error=Not Found, message=No se encontro el producto con id 77, detalles=[]]
manejarValidacion(...) -> status=400 BAD_REQUEST body=ApiError[timestamp=..., status=400, error=Bad Request, message=Datos invalidos, detalles=[nombre: El nombre es obligatorio, precio: El precio es obligatorio]]
manejarGenerico(...) -> status=500 INTERNAL_SERVER_ERROR body=ApiError[timestamp=..., status=500, error=Internal Server Error, message=Ocurrio un error inesperado, detalles=[]]
===== FIN PASO 3 =====
```
(el `timestamp` va a variar en cada corrida — es `Instant.now()`, no lo compares literal)

### 4. `service/ProductoService.java` — reglas de negocio + `open-in-view: false`
**Propósito:** el archivo más importante de la semana. Implementá crear/listar/buscar/
actualizar/eliminar producto usando los repositories (el constructor de inyección ya está
armado, no lo toques). En `application.yml` está `open-in-view: false`: cualquier acceso a
`producto.getCategoria()`/`producto.getSede()` (relaciones LAZY) tiene que resolverse **acá
dentro**, mientras la transacción `@Transactional` sigue abierta — si lo dejás para después
(por ejemplo en el controller o en Jackson al serializar), explota con
`LazyInitializationException`.

**Archivos:**
- [ ] `service/ProductoService.java`
- [ ] Descomentar el bloque PASO 4 en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 4`, tras descomentarlo — sobre el seed de `V4__seed_data.sql`
en una base limpia; los ids reales del producto demo van a variar si ya corriste el bloque antes,
el disparador limpia el resto de la corrida anterior antes de crear):
```
===== PASO 4: ProductoService (reglas de negocio) =====
listar() -> total=3
  3 | Monitor 27 pulgadas | stock=3 | Pantallas | Sede Norte
  2 | Silla ergonomica | stock=5 | Muebles | Sede Central
  1 | Teclado mecanico | stock=15 | Perifericos | Sede Central
obtener(1) -> Teclado mecanico (Perifericos / Sede Central)
conStockBajo(sedeId=1, umbral=10) -> 1 producto(s)
  Silla ergonomica stock=5
crear(...) -> id=4 Mouse inalambrico (disparador) stock=20
actualizar(...) -> precio=39.90 stock=12
eliminar(4) -> ok
===== FIN PASO 4 =====
```
(el orden de `listar()` sale de `Sort.by("nombre")` que arma el disparador — alfabético por
nombre, no por id; el `id=4` del producto demo depende de cuántos productos ya se crearon en la
base antes de esta corrida)

### 5. `controller/ProductoController.java` — endpoints REST
**Propósito:** cablear los endpoints (`GET`/`POST`/`PUT`/`DELETE` sobre `/api/productos` +
`GET /api/productos/stock-bajo`) contra el service. Anotaciones y firmas ya están, solo falta
el cuerpo de cada método. `config/OpenApiConfig.java` ya está completo (solo builder de
metadata Swagger).

**Archivos:**
- [ ] `controller/ProductoController.java`
- [ ] Descomentar el bloque PASO 5 en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 5`, tras descomentarlo — misma base limpia que el Paso 4; el
`id` del `POST` va a variar segun cuántos productos ya existan):
```
===== PASO 5: ProductoController (capa REST) =====
GET /api/productos -> status=200 OK total=3
GET /api/productos/1 -> status=200 OK body=Teclado mecanico
GET /api/productos/stock-bajo?sedeId=2&umbral=5 -> status=200 OK 1 producto(s)
POST /api/productos -> status=201 CREATED id=5
PUT /api/productos/5 -> status=200 OK precio=12.90
DELETE /api/productos/5 -> status=204 NO_CONTENT
===== FIN PASO 5 =====
```

## Checklist de cierre

- [ ] Puedo mapear relaciones `@ManyToOne`/`@JoinColumn` igual que el `@ManyToOne` de TypeORM
- [ ] Entiendo la diferencia entre versionar el esquema con Flyway (`V1__...sql`) y generar
      migraciones automáticas tipo `typeorm migration:generate`
- [ ] Entiendo por qué `open-in-view: false` obliga a resolver relaciones `LAZY` dentro del
      service y evita el `LazyInitializationException` silencioso en la capa de vista
- [ ] Puedo leer/ejecutar un test de integración real con Testcontainers (`ProductoRepositoryIT`,
      requiere Docker corriendo)
