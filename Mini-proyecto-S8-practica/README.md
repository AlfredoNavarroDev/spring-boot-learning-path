# Práctica — Semana 8 (Spring Security: autorización por roles / RBAC)

Mini-proyecto integrador de la semana 8: restringir los endpoints del inventario
según el rol del usuario autenticado, usando los **5 roles reales** del módulo de
inventario de la tesis:

```java
enum Rol { PROPIETARIO, ADMINISTRADOR, VENDEDOR, TECNICO, ABASTECEDOR }
```

Todos los archivos de lógica tienen comentarios `// TODO` en vez de la solución.
Si te trabás, mirá `../Mini-proyecto-S8` (mismo tema ya resuelto).

Después de cada paso corré:

```
mvn compile
```

Para correrlo:

```bash
mvn spring-boot:run
```

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner` arranca con **solo el bloque `PASO 1` activo** (Pasos 1-2
del README — domain/dto/repository — son de solo lectura y se usan ahí nomás
como setup). Los bloques `PASO 2` a `PASO 8` están comentados enteros
(`/* ... */`), cada uno con un `TODO` arriba que dice cuándo descomentarlo.
Corré:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

después de cada paso para comparar contra la "Salida esperada" de esa sección
(no interfiere con `mvn test` ni con un `mvn spring-boot:run` normal, al no
tener el profile `disparador` activo). No hace falta Docker ni una base externa
— este proyecto usa H2 embebido en archivo (`./data/rbac`); si querés datos
limpios entre corridas, borrá esa carpeta antes de arrancar.

> **Ojo con el orden real de arranque:** `SecurityConfig.securityFilterChain(...)`
> es un `@Bean` que Spring **siempre** instancia al levantar el contexto (no
> recién cuando algo lo necesita). Mientras el Paso 5 del README siga en TODO,
> la aplicación entera no arranca — ni con `mvn spring-boot:run` normal, ni con
> el disparador, sea cual sea el bloque activo. Vas a ver la excepción
> `UnsupportedOperationException: TODO` en el log de arranque hasta completar
> ese paso. Por eso el README solo pide `mvn compile` después de cada paso: la
> primera vez que tiene sentido intentar *correr* algo es una vez que los
> Pasos 3, 4 y 5 (`JwtService`, `JwtAuthenticationFilter`, `SecurityConfig`)
> estén los tres completos — ahí podés descomentar `PASO 2` y `PASO 3` juntos
> y ver los tres andando de una.

Para los endpoints protegidos por rol (Pasos 8 y 10), además del propio
`DisparadorRunner` (que arma los JWT en Java directo con `JwtService`, sin
depender de un login real) cada sección de abajo documenta el `curl`
equivalente por rol, igual que harías a mano para probar RBAC.

## Orden sugerido

### 1. `domain/Rol.java`, `domain/Usuario.java`, `domain/Producto.java`, `dto/*.java` — ya completos
**Propósito:** son entidades JPA y DTOs planos (sin lógica de negocio) — el punto
de partida sobre el que arma todo lo demás, no hay nada que practicar en un enum
de constantes o un getter/setter.
**Archivos:** `domain/Rol.java`, `domain/Usuario.java`, `domain/Producto.java`,
`dto/LoginRequest.java`, `dto/RegistroRequest.java`, `dto/ProductoRequest.java`,
`dto/ProductoResponse.java`, `dto/AjusteStockRequest.java`, `dto/TokenResponse.java`,
`dto/UsuarioResponse.java`
- [ ] Leé `Rol` — son los 5 roles reales del módulo de inventario, la base de toda
      la matriz de permisos que viene después

### 2. `repository/*.java` — ya completos
**Propósito:** interfaces `JpaRepository`, sin implementación que escribir (Spring
Data las genera solas) — igual que un `Repository<Entity>` de TypeORM inyectado
por decorador, acá se inyecta por constructor.
**Archivos:** `repository/UsuarioRepository.java`, `repository/ProductoRepository.java`
- [ ] Identificá qué método usa cada uno (`findByEmail`, `existsByEmail`, etc.)

### 3. `security/JwtService.java` — rol como claim del JWT
**Propósito:** esta semana el JWT deja de ser solo "quién sos" (el email/subject)
y pasa a llevar también "qué podés hacer" (el rol), como claim propio.
**Archivos:** `security/JwtService.java`, `security/JwtProperties.java` (ya completo)
- [ ] `generarAccessToken` firma el token con `Jwts.builder()...claim("rol", rol)...`
- [ ] `extraerEmail` / `extraerRol` leen de vuelta el `subject` y el claim `"rol"`
- [ ] `esValido` combina email + expiración
- [ ] Pista clave: el rol viaja DENTRO del token — no hace falta volver a la base
      de datos para saber qué rol tiene el usuario mientras el token sea válido
- [ ] El bloque `PASO 1` en `DisparadorRunner.java` ya viene activo — no hay nada
      que descomentar, corré el disparador directo y comparalo con la salida
      esperada de abajo (ver advertencia en la sección **Disparador** sobre por
      qué esto todavía puede no arrancar)

**Salida esperada** (bloque `PASO 1`, ya activo en `DisparadorRunner`):
```
===== PASO 1: JwtService - rol como claim del JWT =====
Rol.values() -> [PROPIETARIO, ADMINISTRADOR, VENDEDOR, TECNICO, ABASTECEDOR]
generarAccessToken(email, "VENDEDOR") -> eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJkZW1vQHN...
extraerEmail(token) -> demo@softventas.com
extraerRol(token)   -> VENDEDOR
esValido(token, email correcto) -> true
esValido(token, email incorrecto) -> false
===== FIN PASO 1 =====
```

### 4. `security/JwtAuthenticationFilter.java` — authorities directo del claim
**Propósito:** a diferencia de la Semana 7, este filtro no vuelve a consultar
`UsuarioRepository` en cada request — arma las `GrantedAuthority` leyendo el
claim `"rol"` que el JWT ya trae adentro (equivalente a leer `req.user.roles` ya
decodificado por una `JwtStrategy` de Passport).
**Archivos:** `security/JwtAuthenticationFilter.java`, `security/JwtService.java`
- [ ] Si no hay header `Authorization: Bearer ...`, la cadena sigue sin autenticar
- [ ] Si el token es válido, el rol sale de `jwtService.extraerRol(token)` — NUNCA
      de una nueva consulta a `UsuarioRepository`
- [ ] `filterChain.doFilter(request, response)` corre siempre al final, pase lo
      que pase (éxito, token ausente, o excepción)
- [ ] Descomentar el bloque `PASO 2` en `DisparadorRunner.java` (nota: la app
      todavía puede no arrancar hasta que también termines el Paso 5 — ver
      **Disparador**)

**Salida esperada** (bloque `PASO 2`, tras descomentarlo y completar también el
Paso 5 — `SecurityConfig` — que es requisito para que la app arranque):
```
===== PASO 2: JwtAuthenticationFilter - authorities desde el claim del JWT =====
GET /api/productos SIN token -> 403
GET /api/productos CON token (rol VENDEDOR) -> 200 []
===== FIN PASO 2 =====
```
El 403 sin token sale del propio filtro de seguridad (antes de llegar al
controller) y viene con body vacío — distinto del 403 con JSON que vas a ver en
el Paso 10, que sale de `@PreAuthorize` + `GlobalExceptionHandler` ya dentro del
`DispatcherServlet`.

### 5. `security/SecurityConfig.java`, `security/UsuarioDetailsService.java`, `config/SecurityBeansConfig.java` — cadena de filtros y beans
**Propósito:** cablear el filtro JWT en la cadena de Spring Security y habilitar
`@PreAuthorize` a nivel de método, que es donde vive el RBAC de esta semana.
**Archivos:** `security/SecurityConfig.java`, `security/UsuarioDetailsService.java`,
`config/SecurityBeansConfig.java` (beans triviales, ya completos)
- [ ] `@EnableMethodSecurity` está declarado (habilita `@PreAuthorize`)
- [ ] `/api/auth/**` queda `permitAll()`, el resto exige autenticación
- [ ] `jwtAuthenticationFilter` se agrega ANTES de `UsernamePasswordAuthenticationFilter`
- [ ] `UsuarioDetailsService` solo se usa en el login (verificar password), no en
      requests posteriores — esos pasan por el filtro del paso 4
- [ ] Descomentar el bloque `PASO 3` en `DisparadorRunner.java` — **este es el
      primer paso a partir del cual la app realmente arranca** (`securityFilterChain()`
      es un `@Bean` que Spring instancia siempre al levantar el contexto; si
      sigue en TODO, ni la app ni el disparador arrancan con ningún profile)

**Salida esperada** (bloque `PASO 3`, tras descomentarlo — recién acá la app
arranca de verdad):
```
===== PASO 3: SecurityConfig + UsuarioDetailsService =====
authenticate(seed@softventas.com, password correcto) -> autenticado=true authorities=[ROLE_ADMINISTRADOR, ...]
authenticate(seed@softventas.com, password incorrecto) -> BadCredentialsException
POST /api/auth/login (permitAll, body vacio a proposito) -> 400 (nunca 401/403 por estar en /api/auth/**)
===== FIN PASO 3 =====
```

### 6. `service/AuthService.java` — registro y login (constructor ya armado)
**Propósito:** emitir el JWT con el rol correcto una vez que Spring Security
confirmó la contraseña.
**Archivos:** `service/AuthService.java`
- [ ] `registrar` valida email duplicado, hashea el password y guarda el `Usuario`
      con su `rol`
- [ ] `login` autentica con `AuthenticationManager` y arma el token con
      `jwtService.generarAccessToken(email, usuario.getRol().name())`
- [ ] Descomentar el bloque `PASO 4` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 4`, tras descomentarlo):
```
===== PASO 4: AuthService - registro y login =====
authService.registrar(...) -> UsuarioResponse[id=2, email=vendedor.demo@softventas.com, rol=VENDEDOR]
authService.login(...) -> tokenType=Bearer
registrar(email duplicado) -> EmailDuplicadoException: Ya existe una cuenta registrada con el email 'vendedor.demo@softventas.com'
===== FIN PASO 4 =====
```
> El `id=2` sale de que el Paso 3 ya sembró un usuario antes (`id=1`). El H2 es
> un archivo (`./data/rbac`) que persiste entre corridas — si querés ids
> limpios y reproducibles, borrá la carpeta `data/` antes de correr.

### 7. `service/ProductoService.java` — CRUD sin lógica de roles (constructor ya armado)
**Propósito:** el service NO sabe que existen roles — quien decide "puede este rol
llamar a este método" es `@PreAuthorize` en el controller (paso 8), no el service.
**Archivos:** `service/ProductoService.java`
- [ ] `listar`, `crear`, `ajustarStock`, `eliminar` son CRUD plano contra
      `ProductoRepository`, sin ningún `if (rol == ...)` metido adentro
- [ ] Descomentar el bloque `PASO 5` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 5`, tras descomentarlo):
```
===== PASO 5: ProductoService - CRUD plano =====
productoService.crear(...) -> ProductoResponse[id=1, nombre=Taladro, stock=10]
productoService.listar() -> [ProductoResponse[id=1, nombre=Taladro, stock=10]]
productoService.ajustarStock(...) -> ProductoResponse[id=1, nombre=Taladro, stock=25]
ajustarStock(id inexistente) -> ProductoNoEncontradoException: No se encontro el producto con id 99999
===== FIN PASO 5 =====
```

### 8. `controller/ProductoController.java` — matriz de roles con `@PreAuthorize`
**Propósito:** esta es LA lección de la semana — el RBAC vive junto a cada
endpoint con `@PreAuthorize("hasAnyRole(...)")` (equivalente a `@Roles(...)` +
`RolesGuard` en Nest), no en una tabla central separada del código. Las
anotaciones ya están puestas en el archivo — no las borres ni las cambies; sólo
el cuerpo de cada método (la llamada al service) queda en TODO.
**Archivos:** `controller/ProductoController.java`, `service/ProductoService.java`
- [ ] `GET /api/productos` — sin restricción, cualquier rol autenticado
- [ ] `POST /api/productos` — `PROPIETARIO`, `ADMINISTRADOR`, `ABASTECEDOR`
- [ ] `PATCH /api/productos/{id}/stock` — `PROPIETARIO`, `ADMINISTRADOR`,
      `TECNICO`, `ABASTECEDOR`
- [ ] `DELETE /api/productos/{id}` — `PROPIETARIO`, `ADMINISTRADOR`
- [ ] Entendés POR QUÉ cada fila de esa matriz es así (no memorizarla, justificarla)
- [ ] Descomentar el bloque `PASO 6` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 6`, tras descomentarlo — matriz completa, 5
roles x 4 endpoints; `GET`/`POST`/`PATCH` corren contra el producto de setup del
bloque, `DELETE` contra un id `999999` que no existe, para separar "prohibido
por rol" (403) de "prohibido por no existir" (404)):
```
PROPIETARIO    GET=200 POST=201 PATCH=200 DELETE=404
ADMINISTRADOR  GET=200 POST=201 PATCH=200 DELETE=404
VENDEDOR       GET=200 POST=403 PATCH=403 DELETE=403
TECNICO        GET=200 POST=403 PATCH=200 DELETE=403
ABASTECEDOR    GET=200 POST=201 PATCH=200 DELETE=403
```
Fijate que `PROPIETARIO`/`ADMINISTRADOR` sí pasan el `@PreAuthorize` del
`DELETE` (por eso llegan al service y ahí recién chocan con el 404, el id no
existe) mientras que los otros tres roles ni llegan a intentarlo (403 antes).

**curl equivalente** (repetir con `<token-ROL>` = un JWT de cada uno de los 5
roles, generado con `JwtService.generarAccessToken(email, "ROL")` como hace el
disparador, o con el flujo real de `/api/auth/registro` + `/api/auth/login`
del Paso 9):
```bash
curl -i http://localhost:8088/api/productos \
  -H "Authorization: Bearer <token-ROL>"

curl -i -X POST http://localhost:8088/api/productos \
  -H "Authorization: Bearer <token-ROL>" -H "Content-Type: application/json" \
  -d '{"nombre":"X","stock":1}'

curl -i -X PATCH http://localhost:8088/api/productos/1/stock \
  -H "Authorization: Bearer <token-ROL>" -H "Content-Type: application/json" \
  -d '{"stock":5}'

curl -i -X DELETE http://localhost:8088/api/productos/1 \
  -H "Authorization: Bearer <token-ROL>"
```

### 9. `controller/AuthController.java` — registro y login
**Propósito:** exponer `AuthService` como endpoints REST, sin lógica propia.
**Archivos:** `controller/AuthController.java`, `service/AuthService.java`
- [ ] `POST /api/auth/registro` devuelve 201 con el `UsuarioResponse`
- [ ] `POST /api/auth/login` devuelve 200 con el `TokenResponse`
- [ ] Descomentar el bloque `PASO 7` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 7`, tras descomentarlo — flujo end-to-end
real, sin tokens armados a mano como en los pasos anteriores):
```
===== PASO 7: AuthController - registro y login end-to-end via HTTP =====
POST /api/auth/registro -> 201 {"id":3,"email":"http.demo@softventas.com","rol":"PROPIETARIO"}
POST /api/auth/login -> 200 {"accessToken":"eyJhbGciOiJIUzUxMiJ9...","tokenType":"Bearer"}
GET /api/productos con token real de login -> 200 [{"id":1,...},{"id":2,...},{"id":3,...},{"id":4,...}]
===== FIN PASO 7 =====
```

**curl equivalente:**
```bash
curl -i -X POST http://localhost:8088/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"http.demo@softventas.com","password":"clave12345","rol":"PROPIETARIO"}'

curl -i -X POST http://localhost:8088/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"http.demo@softventas.com","password":"clave12345"}'

curl -i http://localhost:8088/api/productos -H "Authorization: Bearer <accessToken del login>"
```

### 10. `exception/*.java` — manejo global de errores
**Propósito:** mapear las excepciones de negocio y de seguridad a códigos HTTP
consistentes, incluyendo la que dispara `@PreAuthorize` cuando el rol no alcanza.
**Archivos:** `exception/EmailDuplicadoException.java`,
`exception/ProductoNoEncontradoException.java`,
`exception/GlobalExceptionHandler.java`, `exception/ApiError.java` (ya completo)
- [ ] `EmailDuplicadoException` / `ProductoNoEncontradoException` → 409 / 404
- [ ] `BadCredentialsException` → 401
- [ ] `AccessDeniedException` (la lanza `@PreAuthorize` cuando el rol no alcanza)
      → 403, equivalente a un `RolesGuard` devolviendo `Forbidden` en Nest
- [ ] `MethodArgumentNotValidException` → 400 con el detalle de campos
- [ ] `Exception` genérica → 500
- [ ] Descomentar el bloque `PASO 8` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 8`, tras descomentarlo — un caso por cada
`@ExceptionHandler`, salvo el genérico de 500 que el disparador no dispara a
propósito):
```
===== PASO 8: GlobalExceptionHandler - mapeo de excepciones a HTTP =====
POST /api/auth/registro (email duplicado) -> 409 {"timestamp":"...","status":409,"error":"Conflict","message":"Ya existe una cuenta registrada con el email 'http.demo@softventas.com'","detalles":[]}
POST /api/auth/login (password incorrecto) -> 401 {"timestamp":"...","status":401,"error":"Unauthorized","message":"Credenciales invalidas","detalles":[]}
POST /api/productos con rol VENDEDOR (sin permiso) -> 403 {"timestamp":"...","status":403,"error":"Forbidden","message":"Tu rol no tiene permiso para esta operacion","detalles":[]}
PATCH /api/productos/888888/stock (id inexistente) -> 404 {"timestamp":"...","status":404,"error":"Not Found","message":"No se encontro el producto con id 888888","detalles":[]}
POST /api/productos (body invalido) -> 400 {"timestamp":"...","status":400,"error":"Bad Request","message":"Datos invalidos","detalles":["stock: debe ser mayor que o igual a 0","nombre: no debe estar vacío"]}
===== FIN PASO 8 =====
```

**curl equivalente** (los primeros cuatro reusan datos de pasos anteriores,
ajustá si corriste el disparador con datos distintos):
```bash
# 409 - email duplicado (repetir el registro del Paso 9)
curl -i -X POST http://localhost:8088/api/auth/registro \
  -H "Content-Type: application/json" \
  -d '{"email":"http.demo@softventas.com","password":"clave12345","rol":"PROPIETARIO"}'

# 401 - password incorrecto
curl -i -X POST http://localhost:8088/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"http.demo@softventas.com","password":"mala"}'

# 403 - rol sin permiso (token de un VENDEDOR)
curl -i -X POST http://localhost:8088/api/productos \
  -H "Authorization: Bearer <token-VENDEDOR>" -H "Content-Type: application/json" \
  -d '{"nombre":"X","stock":1}'

# 404 - id inexistente
curl -i -X PATCH http://localhost:8088/api/productos/888888/stock \
  -H "Authorization: Bearer <token-PROPIETARIO>" -H "Content-Type: application/json" \
  -d '{"stock":1}'

# 400 - validacion de body
curl -i -X POST http://localhost:8088/api/productos \
  -H "Authorization: Bearer <token-PROPIETARIO>" -H "Content-Type: application/json" \
  -d '{"nombre":"","stock":-1}'
```

### 11. Tests (`ProductoRbacIT`, `AuthFlujoJwtIT`) — sin cambios, son el spec
**Propósito:** ya están copiados completos desde la versión resuelta — son la
matriz de RBAC como test ejecutable. Corré `mvn test` contra tu propia
implementación para saber si de verdad quedó bien.
**Archivos:** `src/test/java/.../controller/ProductoRbacIT.java`,
`src/test/java/.../controller/AuthFlujoJwtIT.java`
- [ ] `ProductoRbacIT` prueba cada regla `@PreAuthorize` con un rol permitido Y con
      uno explícitamente denegado (403), usando
      `SecurityMockMvcRequestPostProcessors.user(...).roles(...)` (sin login real)
- [ ] `AuthFlujoJwtIT` es e2e real: registra un `VENDEDOR`, hace login, y confirma
      que el rol viaja correctamente registro → JWT → decisión de `@PreAuthorize`

## Checklist de cierre

- [ ] Puedo diseñar una matriz de permisos por rol y justificar cada fila (no
      solo "porque sí")
- [ ] Entiendo el trade-off de meter el rol en el JWT vs. consultarlo en cada
      request (un cambio de rol no aplica hasta que ese token expire)
- [ ] Sé escribir un test que simule un rol específico sin pasar por login real
- [ ] Probé tanto el camino permitido como el denegado para cada regla
