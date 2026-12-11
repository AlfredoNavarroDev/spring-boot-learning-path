# Práctica — Semana 4 (Spring MVC: REST APIs y controllers)

CRUD REST del inventario, todavía en memoria (sin base de datos, eso llega en
la Semana 5). Completá a mano el `@RestController`, el `@Service` con la
lógica de negocio, el repositorio en memoria y el manejo centralizado de
errores — el equivalente a un CRUD de NestJS con `@Controller`/`@Injectable`/
`class-validator`, pero con las convenciones de Spring MVC. Cada pieza
marcada con `// TODO` tiene el cuerpo reemplazado por un
`throw new UnsupportedOperationException("TODO")`: el proyecto compila tal
cual está, pero los tests fallan hasta que implementes cada método.

```bash
mvn compile
```

Debe compilar limpio desde el principio (los `throw` satisfacen el tipo de
retorno de cada método). Corré `mvn test` para ver cuántos TODOs te faltan.

Para correrlo:

```bash
mvn spring-boot:run
```

- API: http://localhost:8084/api/productos
- Swagger UI: http://localhost:8084/swagger-ui.html

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner` es un `CommandLineRunner` con `@Profile("disparador")` que llama
a los `@Service`/`@RestControllerAdvice`/`@RestController` ya armados por Spring
**en Java directo, sin pasar por HTTP** — para que puedas verificar cada Paso a
medida que lo completás, sin necesitar Postman ni Swagger todavía. Arranca con
solo el bloque `PASO 2` activo (el Paso 1 del README, `domain/dto`, es de solo
lectura y se usa ahí mismo como setup). Los bloques `PASO 3` y `PASO 4` están
comentados enteros (`/* ... */`), cada uno con un `TODO` arriba que dice cuándo
descomentarlo.

Corré esto después de cada Paso para comparar contra la "Salida esperada" de
esa sección:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

En PowerShell el `-D` se rompe si no va entre comillas (Maven lee
`.run.profiles=disparador` como fase, no como propiedad). Ahí usá:

```powershell
mvn spring-boot:run "-Dspring-boot.run.profiles=disparador"
```

**Si corrés desde IntelliJ (Run Configuration Maven)** la regla es al
revés: el campo "Command line" NO necesita comillas, IntelliJ ya envuelve
y escapa el argumento solo al invocar `mvn.cmd` vía `cmd.exe`. Poner
comillas ahí (copiando el truco de PowerShell) duplica el escape y tira
`La sintaxis del comando no es correcta`. Dejá el campo así:

```
spring-boot:run -Dspring-boot.run.profiles=disparador
```

Esa línea **no sirve pegada directo en PowerShell** (falta el `mvn` y
rompe igual sin comillas) — es solo para el campo de la Run Configuration.

Como es un `@Profile("disparador")`, **no** corre con `mvn test` ni con
`mvn spring-boot:run` normal (sin el profile) — solo cuando lo activás
explícitamente. Si corrés el Paso 2 antes de implementarlo vas a ver la app
arrancar, imprimir el encabezado del paso y después morir con
`UnsupportedOperationException: TODO` — es el comportamiento esperado hasta
que completes ese Paso.

## Orden sugerido

### 1. `domain/Producto.java`, `dto/ProductoRequest.java`, `dto/ProductoResponse.java`, `dto/PaginaResponse.java` — entity y DTOs

**Propósito:** ver la separación DTO (entrada/salida) vs entity de dominio,
con Bean Validation (`@NotBlank`, `@NotNull`, `@Positive`, `@PositiveOrZero`)
en el DTO de entrada — el equivalente a los decoradores de `class-validator`
en un `CreateProductoDto` de NestJS. No requieren trabajo: ya están
completos.

**Archivos:** `domain/Producto.java`, `dto/ProductoRequest.java`,
`dto/ProductoResponse.java`, `dto/PaginaResponse.java`

- [x] Leer los cuatro archivos y entender por qué el controller nunca
      devuelve `Producto` directo (sin editar nada)

### 2. `exception/` — excepciones de negocio y manejo centralizado

**Propósito:** excepciones de dominio (404 y 409) con su mensaje, y un
`@RestControllerAdvice` único que las traduce a `ResponseEntity<ApiError>` —
el equivalente a un `ExceptionFilter` global (`@Catch()` + `APP_FILTER`) en
NestJS, en vez de manejar errores dispersos en cada controller.

**Archivos:** `exception/ProductoDuplicadoException.java`,
`exception/ProductoNoEncontradoException.java`, `exception/ApiError.java`
(ya completo, es un record plano), `exception/GlobalExceptionHandler.java`

- [x] `ProductoDuplicadoException(nombre)`: mensaje que incluya el nombre
      duplicado
- [x] `ProductoNoEncontradoException(id)`: mensaje que incluya el id
      buscado
- [x] `GlobalExceptionHandler.manejarNoEncontrado`: 404 con
      `ApiError.de(404, ..., ex.getMessage())`
- [x] `GlobalExceptionHandler.manejarDuplicado`: 409 con
      `ApiError.de(409, ..., ex.getMessage())`
- [x] `GlobalExceptionHandler.manejarValidacion`: 400 mapeando los
      `FieldError` de `MethodArgumentNotValidException` a `"campo: mensaje"`
- [x] `GlobalExceptionHandler.manejarGenerico`: 500 con mensaje genérico
      (nunca el mensaje/stacktrace interno de la excepción)
- [x] El bloque PASO 2 de `DisparadorRunner.java` ya arranca activo (no hace
      falta descomentarlo) — corré `mvn spring-boot:run -Dspring-boot.run.profiles=disparador`
      (en PowerShell: `mvn spring-boot:run "-Dspring-boot.run.profiles=disparador"`)
      y comparalo contra la salida esperada de abajo

**Salida esperada** (bloque `PASO 2`, ya activo en `DisparadorRunner`):
```
===== PASO 2: excepciones de negocio y manejo centralizado =====
Producto (dominio) -> com.alfredodev.miniproyectos4.domain.Producto@7fd99443
ProductoResponse.desde(...) -> ProductoResponse[id=1, nombre=Teclado mecanico, categoria=Perifericos, precio=250.00, stock=15]
ProductoNoEncontradoException(99).getMessage() -> No se encontro el producto con id 99
ProductoDuplicadoException("Teclado mecanico").getMessage() -> Ya existe un producto con el nombre 'Teclado mecanico'
manejarNoEncontrado -> status=404 NOT_FOUND body=ApiError[timestamp=2026-09-29T20:19:09.717078900Z, status=404, error=Not Found, message=No se encontro el producto con id 99, detalles=[]]
manejarDuplicado -> status=409 CONFLICT body=ApiError[timestamp=2026-09-29T20:19:09.720598600Z, status=409, error=Conflict, message=Ya existe un producto con el nombre 'Teclado mecanico', detalles=[]]
manejarValidacion -> status=400 BAD_REQUEST body=ApiError[timestamp=2026-09-29T20:19:09.723133200Z, status=400, error=Bad Request, message=Datos invalidos, detalles=[nombre: El nombre es obligatorio]]
manejarGenerico -> status=500 INTERNAL_SERVER_ERROR body=ApiError[timestamp=2026-09-29T20:19:09.724143600Z, status=500, error=Internal Server Error, message=Ocurrio un error inesperado, detalles=[]]
```
(El `@7fd99443` y los `timestamp=...` van a salir distintos en tu corrida —
son el `hashCode`/reloj real de tu JVM, `Producto` no tiene `@ToString` a
propósito. El resto del texto debería ser idéntico.)

### 3. `repository/ProductoRepository.java` y `service/ProductoService.java` — negocio

**Propósito:** repositorio en memoria (`ConcurrentHashMap` + `AtomicLong`,
seguro ante requests concurrentes) y el service con toda la lógica de
negocio del CRUD — el equivalente al `*.service.ts` de NestJS. El
constructor de `ProductoService` que inyecta `ProductoRepository` ya está
completo, no lo toques.

**Archivos:** `repository/ProductoRepository.java`,
`service/ProductoService.java`

- [x] `ProductoRepository.findAll/findById/existsByNombre/save/existsById/deleteById`
- [x] `ProductoService.listar`: paginado manual sobre la lista en memoria
- [x] `ProductoService.obtener`: buscar por id o lanzar 404
- [x] `ProductoService.crear`: chequeo de duplicado por nombre antes de
      guardar
- [x] `ProductoService.actualizar`: buscar, pisar campos, guardar
- [x] `ProductoService.eliminar`: validar que exista antes de borrar
- [x] `ProductoService.buscarOFallar` (privado): el `orElseThrow` común
- [x] Descomentar el bloque PASO 3 en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo):
```
===== PASO 3: repositorio + service (CRUD en memoria) =====
crear(Teclado) -> ProductoResponse[id=1, nombre=Teclado mecanico, categoria=Perifericos, precio=250.00, stock=15]
crear(Mouse) -> ProductoResponse[id=2, nombre=Mouse inalambrico, categoria=Perifericos, precio=90.00, stock=30]
listar(0,10) -> total=2 contenido=[ProductoResponse[id=1, nombre=Teclado mecanico, categoria=Perifericos, precio=250.00, stock=15], ProductoResponse[id=2, nombre=Mouse inalambrico, categoria=Perifericos, precio=90.00, stock=30]]
obtener(1) -> ProductoResponse[id=1, nombre=Teclado mecanico, categoria=Perifericos, precio=250.00, stock=15]
crear(nombre duplicado) -> lanzo ProductoDuplicadoException: Ya existe un producto con el nombre 'teclado mecanico'
actualizar(2) -> ProductoResponse[id=2, nombre=Mouse inalambrico, categoria=Perifericos, precio=85.00, stock=28]
eliminar(2) -> ok
obtener(id eliminado) -> lanzo ProductoNoEncontradoException: No se encontro el producto con id 2
```

### 4. `controller/ProductoController.java` — endpoints REST

**Propósito:** el controller solo recibe/valida DTOs y delega en el
service, sin lógica de negocio — el equivalente al `@Controller('productos')`
de NestJS. Las anotaciones (`@RestController`, `@RequestMapping`,
`@GetMapping`, etc.) y las firmas de cada método ya están, así Spring sigue
registrando las rutas; solo falta el cuerpo.

**Archivos:** `controller/ProductoController.java`

- [x] `listar`: delegar en `productoService.listar(pagina, tamanio)` → 200
- [x] `obtener`: delegar en `productoService.obtener(id)` → 200
- [x] `crear`: delegar en `productoService.crear(request)` → 201 CREATED
- [x] `actualizar`: delegar en `productoService.actualizar(id, request)` →
      200
- [x] `eliminar`: delegar en `productoService.eliminar(id)` → 204 NO
      CONTENT
- [x] Descomentar el bloque PASO 4 en `DisparadorRunner.java` (requiere
      también el Paso 3 ya hecho)

**Salida esperada** (bloque `PASO 4`, tras descomentarlo):
```
===== PASO 4: endpoints REST (ProductoController llamado directo, sin HTTP) =====
GET /api/productos -> status=200 OK body=PaginaResponse[contenido=[ProductoResponse[id=1, nombre=Teclado mecanico, categoria=Perifericos, precio=250.00, stock=15]], pagina=0, tamanio=10, total=1]
POST /api/productos -> status=201 CREATED body=ProductoResponse[id=3, nombre=Monitor 27 pulgadas, categoria=Monitores, precio=650.00, stock=8]
GET /api/productos/3 -> status=200 OK body=ProductoResponse[id=3, nombre=Monitor 27 pulgadas, categoria=Monitores, precio=650.00, stock=8]
PUT /api/productos/3 -> status=200 OK body=ProductoResponse[id=3, nombre=Monitor 27 pulgadas 4K, categoria=Monitores, precio=720.00, stock=5]
DELETE /api/productos/3 -> status=204 NO_CONTENT
GET /api/productos/3 (eliminado) -> lanzo ProductoNoEncontradoException: No se encontro el producto con id 3
```
(Salida tomada corriendo los Pasos 2-4 seguidos sobre el mismo estado en
memoria, por eso el listado del PASO 4 ya trae el producto creado en el PASO 3
y el id autogenerado sigue la secuencia 1, 2, 3...)

### 5. `config/OpenApiConfig.java` — documentación (ya completo)

**Propósito:** config declarativa de metadata para Swagger/OpenAPI (un
único `@Bean OpenAPI` armado con builder). No es el objetivo pedagógico de
esta semana, así que ya está completo.

**Archivos:** `config/OpenApiConfig.java`

- [x] Leer el bean y confirmar que Swagger UI muestra ese título/versión
      (sin editar nada)

No toques `MiniProyectoS4Application.java` — es el arranque de Spring Boot,
no cambia entre pasos. En `DisparadorRunner.java` lo único que tocás es
descomentar cada bloque `PASO N` cuando corresponda (ver arriba) — no cambies
la lógica de los bloques.

## Checklist de cierre

- [x] Cada endpoint usa el verbo HTTP correcto (`GET`/`POST`/`PUT`/`DELETE`)
      con el status code apropiado (200/201/204/404/409/400)
- [x] El controller nunca expone la entity de dominio: siempre DTO de
      entrada validado con Bean Validation (`ProductoRequest`) y DTO de
      salida (`ProductoResponse`)
- [x] Los errores se manejan en un único `@RestControllerAdvice`, no con
      `try/catch` dispersos en el controller
- [x] Sé testear el controller (`@WebMvcTest` + `MockMvc`, mockeando el
      service) por separado del service (test unitario puro, sin contexto de
      Spring)

¿Te trabaste? La versión resuelta está en [`../Mini-proyecto-S4`](../Mini-proyecto-S4) — mismo código, sin TODOs.
