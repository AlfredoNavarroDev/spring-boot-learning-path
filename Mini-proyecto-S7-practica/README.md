# Práctica — Semana 7 (Spring Security + JWT)

Reimplementá registro + login con JWT sobre una base de usuarios propia (H2
embebido, sin infra externa esta semana). Autenticación **stateless**: cada
request se valida solo con el token que trae, sin sesión de servidor. El código
real fue reemplazado por `TODO`/`throw new UnsupportedOperationException(...)`;
la versión resuelta está en [`../Mini-proyecto-S7`](../Mini-proyecto-S7) por si
te trabás.

Después de cada paso corré:

```
mvn compile
```

Para correrlo:

```bash
mvn spring-boot:run
```

```bash
# Registro
curl -X POST http://localhost:8087/api/auth/registro -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"clave12345"}'

# Login -> devuelve { "accessToken": "...", "tokenType": "Bearer" }
curl -X POST http://localhost:8087/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"clave12345"}'

# Endpoint protegido
curl http://localhost:8087/api/perfil -H "Authorization: Bearer <token>"
```

## Disparador (`DisparadorRunner.java`)

`DisparadorRunner.run` arranca con **solo el bloque `PASO 2` activo** (el Paso 1
del README — `domain`/`dto`/`repository` — ya está completo y no necesita
bloque propio). Los bloques `PASO 3`, `PASO 5` y `PASO 6` están comentados
enteros (`/* ... */`), cada uno con un `TODO` arriba que dice cuándo
descomentarlo. Corré:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=disparador
```

después de cada paso, para comparar contra la "Salida esperada" de cada
sección de abajo. El profile `disparador` no se activa ni en `mvn test` ni en
un `mvn spring-boot:run` normal.

**Ojo con el Paso 4** (`JwtAuthenticationFilter`): no tiene bloque `PASO`
propio en `DisparadorRunner.java`. Es un filtro de servlet — su único punto de
entrada real es `doFilterInternal(HttpServletRequest, HttpServletResponse,
FilterChain)`, objetos que no existen fuera de un request HTTP real, y para
verlo "funcionar" además hace falta un endpoint protegido que responda de
verdad (`PerfilController`, Paso 6). Por eso se verifica junto con el Paso 6,
en la segunda mitad de ese bloque: el `CommandLineRunner` corre **después**
de que el Tomcat embebido ya arrancó, así que ahí mismo el disparador usa
`java.net.http.HttpClient` para pegarle al servidor real — eso sí ejercita
`SecurityConfig` + `JwtAuthenticationFilter` + los controllers tal como los ve
un cliente HTTP de verdad, cosa que llamar a los métodos en Java directo no
puede probar. Como smoke-test adicional (no reemplaza el disparador, lo
complementa) tenés los mismos `curl` documentados junto a los Pasos 3/4 y 6
más abajo.

## Orden sugerido

### 1. `domain/Usuario.java` + `dto/*.java` + `repository/UsuarioRepository.java` — ya completo
**Propósito:** entity JPA y DTOs planos de entrada/salida, sin lógica que completar.
**Archivos:** `domain/Usuario.java`, `dto/LoginRequest.java`, `dto/RegistroRequest.java`,
`dto/TokenResponse.java`, `dto/UsuarioResponse.java`, `repository/UsuarioRepository.java`
- [ ] Entendés por qué `UsuarioResponse` nunca expone `passwordHash`

### 2. `security/JwtProperties.java` + `security/JwtService.java` — emisión/validación de tokens
**Propósito:** responsabilidad única — emitir y validar JWT. No sabe nada de usuarios de
base de datos ni de HTTP (equivalente a una `JwtStrategy`/`JwtService` de Nest, pero
invocado explícitamente en vez de por decorators).
**Archivos:** `security/JwtProperties.java` (completo), `security/JwtService.java` (TODO)
- [ ] `generarAccessToken` — `subject` = email, claim custom `"rol"`, `issuedAt`,
      `expiration` a partir de `accessTokenMinutes`, firmado con `signWith(signingKey)`
- [ ] `extraerEmail`/`esValido`/`estaExpirado` — parseo y verificación de firma con
      `Jwts.parser().verifyWith(signingKey)...`
- [ ] Secreto de firma (`app.jwt.secret`) viene de la variable de entorno `JWT_SECRET`;
      el valor en `application.yml` es solo el default de desarrollo local

**Salida esperada** (bloque `PASO 2`, ya activo en `DisparadorRunner`):
```
===== PASO 2: JwtService — emitir y validar JWT =====
generarAccessToken("demo@correo.com", "CLIENTE") -> eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJkZW1vQ... (JWT completo; tu firma/timestamps van a variar)
extraerEmail(token) -> demo@correo.com
esValido(token, "demo@correo.com") -> true
esValido(token, "otro@correo.com") -> false
===== FIN PASO 2 =====
```

### 3. `security/UsuarioDetailsService.java` + `security/SecurityConfig.java`
**Propósito:** puente entre `UsuarioRepository` y el `UserDetails` que Spring Security
espera, más las reglas globales de la cadena de filtros HTTP.
**Archivos:** `security/UsuarioDetailsService.java` (TODO), `security/SecurityConfig.java` (TODO),
`config/SecurityBeansConfig.java` (ya completo — beans triviales, sin lógica real)
- [ ] `loadUserByUsername` — busca por email, `orElseThrow` a `UsernameNotFoundException`,
      mapea a `User` con authority `"ROLE_" + rol`
- [ ] `securityFilterChain` — CSRF disabled, sesión `STATELESS`, `/api/auth/**` público,
      el resto autenticado, filtro JWT antes de `UsernamePasswordAuthenticationFilter`
- [ ] `PasswordEncoder` (`BCryptPasswordEncoder`) — equivalente a `bcrypt.hash()`/`bcrypt.compare()`
- [ ] Descomentar el bloque `PASO 3` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo):
```
===== PASO 3: UsuarioDetailsService — puente UsuarioRepository -> UserDetails =====
loadUserByUsername("detalle@correo.com") -> username=detalle@correo.com, authorities=[ROLE_CLIENTE]
loadUserByUsername("no-existe@correo.com") -> UsernameNotFoundException: Usuario no encontrado: no-existe@correo.com
(SecurityConfig ya no rompe el arranque del contexto: revisalo con los curls del Paso 3/4 en el README una vez que también tengas el Paso 4 y el Paso 6 hechos)
===== FIN PASO 3 =====
```

`securityFilterChain` no se puede invocar en Java directo (necesita un
`HttpSecurity` real de un contexto web arrancando) — si el disparador llegó
hasta acá sin que `mvn spring-boot:run -Dspring-boot.run.profiles=disparador`
fallara al levantar el contexto, ese bean ya no tira
`UnsupportedOperationException`. La confirmación completa (rutas públicas vs.
protegidas) es HTTP-bound — smoke-test una vez que también tengas el Paso 4:

```bash
# Sin token -> 403 (Forbidden, sin AuthenticationEntryPoint custom)
curl -i http://localhost:8087/api/perfil

# Registro/login siguen públicos aunque el resto ya este protegido
curl -X POST http://localhost:8087/api/auth/registro -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"clave12345"}'
```

### 4. `security/JwtAuthenticationFilter.java` — corre una vez por request
**Propósito:** equivalente a una `JwtStrategy` de Passport corriendo como filtro de
servlet: lee el header, valida el token y puebla el `SecurityContext` antes de que
Spring evalúe `authorizeHttpRequests`/`@PreAuthorize`.
**Archivos:** `security/JwtAuthenticationFilter.java` (TODO)
- [ ] Sin header `Bearer` → deja pasar la request tal cual
- [ ] Con header → extrae email, carga `UserDetails`, valida el token, puebla el
      `SecurityContext`; cualquier excepción se traga (no se propaga) y limpia el contexto
- [ ] `filterChain.doFilter(request, response)` al final SIEMPRE se ejecuta — no rompe
      la cadena de filtros aunque el resto del método no haga nada

**Sin bloque `PASO` propio en `DisparadorRunner.java`:** este filtro solo se
ejercita con un `HttpServletRequest`/`HttpServletResponse` reales, que no
existen en un `CommandLineRunner` en Java puro. Se verifica junto con el
Paso 6 (bloque `PASO 6 (parte 2)`, vía `HttpClient` contra el servidor
embebido ya arrancado). Como smoke-test adicional, una vez que también
tengas el Paso 6 hecho:

```bash
# Sin header Bearer -> el filtro no puebla el SecurityContext -> 403
curl -i http://localhost:8087/api/perfil

# Con token invalido -> el filtro atrapa la excepcion y limpia el contexto -> 403
curl -i http://localhost:8087/api/perfil -H "Authorization: Bearer token-invalido"

# Con token valido (pedilo primero con /api/auth/login) -> 200
curl -i http://localhost:8087/api/perfil -H "Authorization: Bearer <token>"
```

### 5. `service/AuthService.java` — registro y login
**Propósito:** lógica de negocio de auth, sin acoplarse a HTTP.
**Archivos:** `service/AuthService.java` (TODO; constructor de inyección ya completo)
- [ ] `registrar` — chequea email duplicado, hashea el password con `PasswordEncoder`,
      guarda y mapea a `UsuarioResponse`
- [ ] `login` — delega la verificación de password al `AuthenticationManager`, nunca
      compara hashes a mano
- [ ] Descomentar el bloque `PASO 5` en `DisparadorRunner.java`

**Salida esperada** (bloque `PASO 5`, tras descomentarlo — los `id` reales
dependen de cuántas veces corriste el disparador antes):
```
===== PASO 5: AuthService — registro y login =====
registrar(...) -> UsuarioResponse[id=2, email=ana@correo.com, rol=CLIENTE]
registrar(...) repetido -> EmailDuplicadoException: Ya existe una cuenta registrada con el email 'ana@correo.com'
login(...) -> TokenResponse[accessToken=eyJhbGciOiJIUzUxMiJ9..., tokenType=Bearer]
login(...) con password incorrecta -> BadCredentialsException: Bad credentials
===== FIN PASO 5 =====
```

### 6. `controller/AuthController.java` + `controller/PerfilController.java` + `exception/*.java`
**Propósito:** capa HTTP (solo orquesta, sin lógica) y manejo centralizado de errores,
equivalente a un `ExceptionFilter` global de Nest (`@Catch()` + `APP_FILTER`).
**Archivos:** `controller/AuthController.java` (TODO), `controller/PerfilController.java` (TODO),
`exception/EmailDuplicadoException.java` (TODO), `exception/GlobalExceptionHandler.java` (TODO),
`exception/ApiError.java` (ya completo — DTO plano)
- [ ] `POST /api/auth/registro` → 201 + `UsuarioResponse`
- [ ] `POST /api/auth/login` → 200 + `TokenResponse { accessToken, tokenType }`
- [ ] `GET /api/perfil` — endpoint protegido, responde con `principal.getName()`
- [ ] `EmailDuplicadoException` → 409, `BadCredentialsException` → 401 con mensaje
      genérico (nunca revela si el email existe), validación → 400, resto → 500 genérico
- [ ] Descomentar el bloque `PASO 6` en `DisparadorRunner.java` (incluye la parte 2,
      con HTTP real — requiere también el Paso 3 y el Paso 4 ya hechos)

**Salida esperada** (bloque `PASO 6`, llamando a los beans en Java directo —
sin pasar por el `DispatcherServlet`, por eso acá no hay 400/500 de
validación, eso lo dispara un request HTTP real más abajo):
```
===== PASO 6: Controllers + GlobalExceptionHandler (Java directo) =====
authController.registrar(...) -> status=201 CREATED, body=UsuarioResponse[id=3, email=beto@correo.com, rol=CLIENTE]
authController.login(...) -> status=200 OK, body=TokenResponse[accessToken=eyJhbGciOiJIUzUxMiJ9..., tokenType=Bearer]
perfilController.miPerfil(...) -> status=200 OK, body=Autenticado como: beto@correo.com
manejarDuplicado(...) -> status=409 CONFLICT, body=ApiError[timestamp=..., status=409, error=Conflict, message=Ya existe una cuenta registrada con el email 'beto@correo.com', detalles=[]]
manejarCredencialesInvalidas(...) -> status=401 UNAUTHORIZED, body=ApiError[timestamp=..., status=401, error=Unauthorized, message=Credenciales invalidas, detalles=[]]
===== FIN PASO 6 (Java directo) =====
```

**Salida esperada** (bloque `PASO 6 (parte 2)`, HTTP real contra el servidor
embebido — esto es lo que también prueba `SecurityConfig`, Paso 3, y
`JwtAuthenticationFilter`, Paso 4, funcionando juntos):
```
===== PASO 6 (parte 2): flujo HTTP real end-to-end =====
POST /api/auth/registro -> 201 {"id":4,"email":"http.demo@correo.com","rol":"CLIENTE"}
POST /api/auth/registro (duplicado) -> 409 {"timestamp":"...","status":409,"error":"Conflict","message":"Ya existe una cuenta registrada con el email 'http.demo@correo.com'","detalles":[]}
POST /api/auth/registro (invalido) -> 400 {"timestamp":"...","status":400,"error":"Bad Request","message":"Datos invalidos","detalles":["password: La contrasena debe tener al menos 8 caracteres","email: El email no tiene un formato valido"]}
POST /api/auth/login -> 200 {"accessToken":"eyJhbGciOiJIUzUxMiJ9...","tokenType":"Bearer"}
POST /api/auth/login (password incorrecta) -> 401 {"timestamp":"...","status":401,"error":"Unauthorized","message":"Credenciales invalidas","detalles":[]}
GET /api/perfil (sin token) -> 403
GET /api/perfil (token invalido) -> 403
GET /api/perfil (token valido) -> 200 Autenticado como: http.demo@correo.com
===== FIN PASO 6 (parte 2) =====
```

Como smoke-test manual equivalente (además del disparador, no en su lugar):
```bash
curl -X POST http://localhost:8087/api/auth/registro -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"clave12345"}'
# -> 201 { "id": 1, "email": "ana@correo.com", "rol": "CLIENTE" }

curl -X POST http://localhost:8087/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"ana@correo.com","password":"clave12345"}'
# -> 200 { "accessToken": "...", "tokenType": "Bearer" }

curl http://localhost:8087/api/perfil -H "Authorization: Bearer <token del login>"
# -> 200 "Autenticado como: ana@correo.com"
```

### 7. Tests (`JwtServiceTest`, `AuthServiceTest`, `AuthFlujoCompletoIT`) — ya completo
**Propósito:** verificar tu implementación sin tocarlos (definen el contrato esperado).
- [ ] `JwtServiceTest` — unitario puro: emisión/validación de tokens
- [ ] `AuthServiceTest` — unitario con Mockito: registro, email duplicado, login
- [ ] `AuthFlujoCompletoIT` — **e2e real** (`@SpringBootTest` + `MockMvc`, sin mocks):
      registro → login → acceso a `/api/perfil` con el token recibido. Incluye los
      casos negativos explícitos (sin token, token inválido, credenciales inválidas → 401)

## Checklist de cierre

- [ ] Entiendo por qué la autenticación es stateless (nada de sesión de servidor)
- [ ] Sé qué hace cada pieza: `JwtService` (tokens) vs. `JwtAuthenticationFilter`
      (por request) vs. `SecurityConfig` (reglas globales)
- [ ] Nunca comparo hashes de password a mano — siempre vía `AuthenticationManager`
- [ ] Probé el flujo completo (no solo el camino feliz) con un test e2e real, incluyendo
      los casos negativos (sin token, token inválido, credenciales inválidas)
