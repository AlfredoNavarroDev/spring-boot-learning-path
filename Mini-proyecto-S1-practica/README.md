# Práctica — Semana 1 (Java / Spring Boot path)

Ejercicio para completar a mano: fundamentos de Java puro (records, excepciones,
Stream API) sobre un mini-inventario. Todos los archivos tienen comentarios
`TODO` en vez de la solución. Si te trabás, mirá `../Mini-proyecto-S1` (mismo
tema ya resuelto).

Después de cada paso corré:
```
mvn compile
```
Cuando termines, corré `mvn test` para validar contra los tests reales.

## Disparador (`Main.java`)

`Main.java` arranca con **solo el bloque `PASO 1-2` activo**; el bloque
`PASO 3` está comentado entero (envuelto en `/* ... */`) con un `TODO` arriba
que dice cuándo descomentarlo. A medida que completás cada paso, descomentás
el bloque correspondiente y volvés a correr `Main` para comparar la salida
contra el "Salida esperada" de cada paso de abajo — es tu forma de validar sin
mirar `../Mini-proyecto-S1`.

## Orden sugerido

### 1. `Producto.java` — record inmutable con validación
**Propósito:** modelar el dato base del inventario, con la regla de negocio más
simple posible (stock no negativo) para practicar validación en constructor compacto.
**Archivos:** `Producto.java`, `StockNegativoException.java`
- [ ] Bloque de validación en el constructor compacto: lanza `StockNegativoException` si `stock < 0`

**Salida esperada** (bloque `PASO 1-2`, ya activo):
```
Producto valido creado: Producto[id=P1, nombre=Mouse inalambrico, precio=19.99, stock=20]

== Intentando crear un producto con stock negativo ==
Error esperado: <tu mensaje, ver Paso 2>
```

### 2. `StockNegativoException.java` / `ProductoDuplicadoException.java` — excepciones de dominio
**Propósito:** practicar excepciones personalizadas con mensaje descriptivo, en vez de devolver null/false.
**Archivos:** `StockNegativoException.java`, `ProductoDuplicadoException.java`
- [ ] `StockNegativoException` — mensaje que incluya el stock inválido
- [ ] `ProductoDuplicadoException` — mensaje que incluya el id duplicado

**Salida esperada:** el mensaje de `StockNegativoException` se ve en el bloque
`PASO 1-2` de arriba; el de `ProductoDuplicadoException` recién se ve al
descomentar el bloque `PASO 3` (abajo).

### 3. `Inventario.java` — Stream API sobre `List<Producto>`
**Propósito:** practicar filtrado, agrupamiento y agregación con Stream API.
**Archivos:** `Inventario.java`
- [ ] `agregar(Producto)` — rechaza duplicados por `id` con `anyMatch` + lanza `ProductoDuplicadoException`
- [ ] `buscarPorNombre(String)` — `filter` + `contains` case-insensitive
- [ ] `productosConStockBajo(int umbral)` — `filter` por `stock() < umbral`
- [ ] `agruparPorRangoDePrecio()` — `Collectors.groupingBy` en 4 rangos (`0-50`, `50-100`, `100-200`, `200+`)
- [ ] `valorTotalInventario()` — `mapToDouble` + `sum` de `precio * stock`
- [ ] Descomentar el bloque `PASO 3` en `Main.java`

**Salida esperada** (bloque `PASO 3`, tras descomentarlo):
```
== Busqueda por nombre ("teclado") ==
Producto[id=P2, nombre=Teclado mecanico, precio=49.99, stock=2]

== Valor total del inventario ==
2765.75

== Productos con stock bajo (umbral = 5) ==
Producto[id=P2, ...]
Producto[id=P3, ...]

== Productos agrupados por rango de precio ==
0-50 -> [P1, P2]
100-200 -> [P4]
200+ -> [P3]

== Intentando agregar un producto con id duplicado ==
Error esperado: <tu mensaje, ver Paso 2>
```

## Checklist de cierre

- [ ] `mvn test` pasa completo (`InventarioTest`, `ProductoTest`)
- [ ] Puedo escribir un record inmutable con validación en el constructor compacto sin mirar referencia
- [ ] Puedo resolver filtrado, agrupamiento y agregación con Stream API sin mirar referencia
