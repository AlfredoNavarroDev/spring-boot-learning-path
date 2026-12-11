# Práctica — Semana 9 (Proyecto final: sistema de inventario completo)

Copia de práctica de [`../Mini-proyecto-S9`](../Mini-proyecto-S9) con el código real
reemplazado por `TODO`s. Esta semana no introduce conceptos nuevos: consolida todo el
recorrido anterior en un solo proyecto — JPA/PostgreSQL (S5), JWT (S7), RBAC de 5 roles
(S8) — y le suma Swagger, Docker y CI, el mismo tipo de "todo junto en un repo" que ya
armaste en un backend Nest con TypeORM. Si te trabás, la versión resuelta está en
`../Mini-proyecto-S9`.

Después de cada paso corré:

```
mvn compile
```

Para correrlo de punta a punta:

```bash
docker compose up -d --build
```

- API: http://localhost:8089/api/productos
- Swagger UI: http://localhost:8089/swagger-ui.html

> **Nota sobre `pom.xml`:** en Spring Boot 4, `flyway-core` solo **no alcanza** — la
> autoconfiguración de Flyway (`FlywayAutoConfiguration`) vive en
> `spring-boot-starter-flyway`, que es obligatorio como dependencia (además de
> `flyway-database-postgresql` para el dialecto). Sin el starter, Flyway no corre las
> migraciones al arrancar y las tablas simplemente no existen.

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner.run` arranca con **solo el bloque `PASO 2` activo** (seguridad y
errores — incluye como setup de solo lectura el dominio sembrado por Flyway, que es
el Paso 1). Los bloques `PASO 3` (servicios) y `PASO 4` (endpoints REST) están
comentados enteros (`/* ... */`), cada uno con un `TODO` arriba que dice cuándo
descomentarlo. Es un `CommandLineRunner` con `@Profile("disparador")`, así que **no**
corre en `mvn test` ni en un `mvn spring-boot:run` normal — solo con:

```bash
docker compose up -d postgres
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

El Paso 4 usa el propio servidor embebido (Tomcat ya está arriba cuando el
`CommandLineRunner` corre) para pegarle a `http://localhost:8089` con
`java.net.http.HttpClient` — no hace falta Postman ni curl para verlo, pero abajo
están los curls equivalentes por si querés probarlo a mano o contra roles que el
runner no cubre.

## Orden sugerido

Dominio, DTOs y repositorios ya están completos (son S5/S8 ya practicados); el foco de
esta semana es la integración: seguridad, negocio y endpoints.

### 1. `domain/*.java`, `dto/*.java`, `repository/*.java`, `db/migration/*.sql` (ya completo)
**Propósito:** entidades JPA (`Categoria`, `Producto`, `Sede`, `Usuario`) con sus
relaciones y el enum `Rol`, DTOs planos, interfaces `JpaRepository` y las migraciones
Flyway versionadas — todo ya practicado en S5 (JPA) y S8 (RBAC/`Rol`). Repasalas para
tener fresco el modelo antes de tocar seguridad/negocio, pero no hay nada que completar
acá.

**Archivos:**
- [ ] `domain/Categoria.java`, `domain/Producto.java`, `domain/Rol.java`, `domain/Sede.java`, `domain/Usuario.java`
- [ ] `dto/*.java`, `exception/ApiError.java`
- [ ] `repository/*.java`
- [ ] `src/main/resources/db/migration/V1__create_usuarios.sql` .. `V5__seed_data.sql`

### 2. `security/*.java`, `config/SecurityBeansConfig.java`, `exception/*` — seguridad y errores
**Propósito:** el mismo criterio que ya usaste en S7/S8: `JwtService` firma y valida el
token con el **rol como claim** (`claim("rol", rol)`) para que `JwtAuthenticationFilter`
arme las `GrantedAuthority` sin volver a consultar `UsuarioRepository` en cada request.
`SecurityConfig` cablea la cadena de filtros (rutas públicas, `STATELESS`, filtro JWT
antes que el de user/password). `SecurityBeansConfig` expone los beans (`PasswordEncoder`,
`DaoAuthenticationProvider`, `AuthenticationManager`) que el login necesita. Las
excepciones de dominio necesitan un mensaje útil en el constructor, y
`GlobalExceptionHandler` centraliza el mapeo a HTTP — incluido `AccessDeniedException` →
`403`, el que dispara `@PreAuthorize` cuando el rol no alcanza.

**Archivos:**
- [ ] `security/JwtService.java`
- [ ] `security/JwtAuthenticationFilter.java` (dejá `filterChain.doFilter(request, response);` al final, pase lo que pase)
- [ ] `security/SecurityConfig.java`
- [ ] `security/UsuarioDetailsService.java`
- [ ] `config/SecurityBeansConfig.java`
- [ ] `exception/CategoriaNoEncontradaException.java`, `exception/SedeNoEncontradaException.java`, `exception/ProductoNoEncontradoException.java`, `exception/EmailDuplicadoException.java`
- [ ] `exception/GlobalExceptionHandler.java`

**Salida esperada** (bloque `PASO 2`, ya activo en `DisparadorRunner`, corriendo con
`mvn spring-boot:run -Dspring-boot.run.profiles=disparador` contra Postgres real):
```
===== PASO 2: seguridad y errores =====
-- setup (Paso 1, ya completo): dominio sembrado por Flyway --
categoria -> id=1, nombre=Perifericos
categoria -> id=2, nombre=Muebles
categoria -> id=3, nombre=Pantallas
sede -> id=1, nombre=Sede Central, ciudad=Lima
sede -> id=2, nombre=Sede Norte, ciudad=Trujillo
producto -> id=1, nombre=Teclado mecanico, categoria=Perifericos, sede=Sede Central
producto -> id=2, nombre=Silla ergonomica, categoria=Muebles, sede=Sede Central
producto -> id=3, nombre=Monitor 27 pulgadas, categoria=Pantallas, sede=Sede Norte
-- PasswordEncoder --
encode("clave12345") -> $2a$10$0nL... (bcrypt, largo=60)
matches("clave12345", hash) -> true
matches("otra", hash) -> false
-- Usuario de prueba directo por repositorio (AuthService.registrar es Paso 3, todavia no) --
usuario guardado -> id=1, email=seguridad.demo@inventario.com, rol=ADMINISTRADOR
-- JwtService --
generarAccessToken -> eyJhbGciOiJIUzUxMiJ9...
extraerEmail(token) -> seguridad.demo@inventario.com
extraerRol(token) -> ADMINISTRADOR
esValido(token, email correcto) -> true
esValido(token, email incorrecto) -> false
-- UsuarioDetailsService --
loadUserByUsername -> username=seguridad.demo@inventario.com, authorities=[ROLE_ADMINISTRADOR]
-- GlobalExceptionHandler (invocado en Java directo, sin pasar por HTTP) --
manejarDuplicado -> 409 CONFLICT ApiError[status=409, error=Conflict, message=Ya existe una cuenta registrada con el email 'seguridad.demo@inventario.com', detalles=[]]
manejarNoEncontrado -> 404 NOT_FOUND ApiError[status=404, error=Not Found, message=No se encontro el producto con id 999, detalles=[]]
manejarCredencialesInvalidas -> 401 UNAUTHORIZED ApiError[status=401, error=Unauthorized, message=Credenciales invalidas, detalles=[]]
manejarAccesoDenegado -> 403 FORBIDDEN ApiError[status=403, error=Forbidden, message=Tu rol no tiene permiso para esta operacion, detalles=[]]
manejarGenerico -> 500 INTERNAL_SERVER_ERROR ApiError[status=500, error=Internal Server Error, message=Ocurrio un error inesperado, detalles=[]]
===== FIN PASO 2 =====
```
(el `timestamp` de cada `ApiError` se omitió arriba porque cambia en cada corrida)

### 3. `service/AuthService.java`, `service/ProductoService.java` — el corazón de la integración
**Propósito:** acá se junta todo. `AuthService.registrar` valida email duplicado, hashea
la password (nunca texto plano) y persiste con el rol elegido; `login` delega en
`AuthenticationManager` (que dispara `UsuarioDetailsService` + `PasswordEncoder` por
debajo) y emite el JWT con `jwtService.generarAccessToken(...)`. `ProductoService` resuelve
categoría/sede antes de crear un producto y no sabe nada de roles — esa decisión vive en
el `@PreAuthorize` del controller, no acá. Los constructores de inyección ya están
armados, no los toques.

**Archivos:**
- [ ] `service/AuthService.java`
- [ ] `service/ProductoService.java`
- [ ] Descomentar el bloque `PASO 3` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo, contra Postgres real):
```
===== PASO 3: AuthService + ProductoService =====
-- AuthService.registrar --
registrar -> UsuarioResponse[id=2, email=vendedor.demo@inventario.com, rol=VENDEDOR]
registrar duplicado -> Ya existe una cuenta registrada con el email 'vendedor.demo@inventario.com'
-- AuthService.login --
login -> tokenType=Bearer, accessToken(len)=227
login credenciales invalidas -> BadCredentialsException: Bad credentials
-- ProductoService --
listar -> total=3, primero=ProductoResponse[id=1, nombre=Teclado mecanico, precio=189.90, stock=15, categoria=Perifericos, sede=Sede Central]
crear -> ProductoResponse[id=4, nombre=Mouse inalambrico, precio=79.90, stock=20, categoria=Perifericos, sede=Sede Central]
crear categoria inexistente -> No se encontro la categoria con id 999
ajustarStock -> stock=5
obtener tras eliminar -> No se encontro el producto con id 4
===== FIN PASO 3 =====
```

### 4. `controller/AuthController.java`, `controller/ProductoController.java` — endpoints REST
**Propósito:** cablear cada endpoint contra su service. Las anotaciones `@PreAuthorize`
con los 5 roles **ya están puestas y no se tocan** (igual que en S8) — la matriz de
permisos ya fue diseñada, tu trabajo es solo completar qué hace cada método. Sumale
`config/OpenApiConfig.java`, ya completo por ser un builder simple de metadata Swagger.

**Archivos:**
- [ ] `controller/AuthController.java`
- [ ] `controller/ProductoController.java`
- [ ] `config/OpenApiConfig.java` (ya completo)
- [ ] Descomentar el bloque `PASO 4` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 4`, tras descomentarlo — le pega al propio servidor
embebido en `http://localhost:8089` con `java.net.http.HttpClient`, sin Postman ni curl):
```
===== PASO 4: endpoints REST =====
POST /api/auth/registro -> 201 {"id":3,"email":"abastecedor.demo@inventario.com","rol":"ABASTECEDOR"}
POST /api/auth/login -> 200 {"accessToken":"eyJhbGciOiJIUzUxMiJ9...","tokenType":"Bearer"}
GET /api/productos sin token -> 401
GET /api/productos con token -> 200 {"content":[{"id":1,"nombre":"Teclado mecanico",...}],"totalElements":3,...}
POST /api/productos (ABASTECEDOR, permitido) -> 201 {"id":5,"nombre":"Webcam HD","precio":149.90,"stock":10,"categoria":"Perifericos","sede":"Sede Central"}
DELETE /api/productos/1 (ABASTECEDOR, prohibido por @PreAuthorize) -> 403 {"timestamp":"...","status":403,"error":"Forbidden","message":"Tu rol no tiene permiso para esta operacion","detalles":[]}
===== FIN PASO 4 =====
```

**Salida real capturada** (`curl -i`, sin token, contra la app corriendo con el fix del
`AuthenticationEntryPoint` — Docker/Postgres levantado y `mvn spring-boot:run` en
`Mini-proyecto-S9`, puerto `8089`):
```
HTTP/1.1 401
Content-Type: application/json;charset=UTF-8

{"timestamp":"2026-09-29T20:39:17.143092100Z","status":401,"error":"Unauthorized","message":"No autenticado: se requiere un token valido","detalles":[]}
```

> `GET /api/productos` sin token ahora da **401**, no 403. `SecurityConfig` registra un
> `AuthenticationEntryPoint` (`.exceptionHandling(ex -> ex.authenticationEntryPoint(...))`)
> que intercepta el caso "no autenticado" antes de que llegue como `AccessDeniedException`
> — sin ese entry point, Spring Security resolvía un request anónimo contra
> `anyRequest().authenticated()` como acceso denegado (pasaba por `manejarAccesoDenegado`,
> el mismo handler que usa `@PreAuthorize`), porque el rol ANONYMOUS "está autenticado"
> a nivel del filtro. El 403 de `@PreAuthorize`/RBAC (ver `DELETE /api/productos/1` arriba)
> sigue intacto y sin tocar.

**Curls equivalentes** (útiles para probar a mano, o roles que el runner no cubre —
reemplazá `$TOKEN` con el `accessToken` de la respuesta del login; puerto real de
`application.yml`, `8089`):
```bash
# registro
curl -s -X POST http://localhost:8089/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"abastecedor.demo@inventario.com","password":"clave12345","rol":"ABASTECEDOR"}'

# login (copiá el accessToken de la respuesta)
curl -s -X POST http://localhost:8089/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"abastecedor.demo@inventario.com","password":"clave12345"}'

TOKEN="<accessToken de la respuesta anterior>"

# sin token -> 401 (no autenticado)
curl -s -o /dev/null -w "%{http_code}\n" http://localhost:8089/api/productos

# con token -> 200
curl -s http://localhost:8089/api/productos -H "Authorization: Bearer $TOKEN"

# crear como ABASTECEDOR -> 201 (permitido por @PreAuthorize)
curl -s -X POST http://localhost:8089/api/productos \
  -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" \
  -d '{"nombre":"Webcam HD","precio":149.90,"stock":10,"categoriaId":1,"sedeId":1}'

# borrar como ABASTECEDOR -> 403 (prohibido: eliminar es solo PROPIETARIO/ADMINISTRADOR)
curl -s -X DELETE http://localhost:8089/api/productos/1 -H "Authorization: Bearer $TOKEN"

# body invalido -> 400 con el detalle de campos (dispara manejarValidacion)
curl -s -X POST http://localhost:8089/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"no-es-un-email","password":"corta","rol":"VENDEDOR"}'
```

Salida real del último curl (validación, `MethodArgumentNotValidException` →
`manejarValidacion`, el único `TODO` de `GlobalExceptionHandler` que el runner no
ejercita en Java directo porque requiere el binding de `@Valid` sobre un body HTTP real):
```json
{"timestamp":"2026-09-29T20:24:54.804Z","status":400,"error":"Bad Request","message":"Datos invalidos","detalles":["email: El email no tiene un formato valido","password: La contrasena debe tener al menos 8 caracteres"]}
```

## Checklist de cierre

- [ ] Puedo trazar el pipeline completo de una request: JPA/PostgreSQL → JWT → RBAC
      (`@PreAuthorize`) → Swagger documentándolo → tests → todo corriendo en Docker → CI
      verificándolo en cada push
- [ ] Entiendo por qué el test final (`InventarioFlujoCompletoIT`) usa **Postgres real
      vía Testcontainers** y no H2: valida el flujo end-to-end (registro → login → JWT →
      RBAC → CRUD) contra el mismo motor de base de datos que corre en producción, no
      contra una aproximación en memoria que puede esconder diferencias de SQL/tipos
- [ ] Sé por qué `spring-boot-starter-flyway` es obligatorio en Spring Boot 4 (no alcanza
      con `flyway-core` solo)
- [ ] Corrí `docker compose up -d --build` de punta a punta y probé el flujo completo
      contra `http://localhost:8089` (registro, login, y un endpoint protegido con cada rol)
