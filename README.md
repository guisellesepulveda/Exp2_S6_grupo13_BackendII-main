# Minimarket Plus — Backend II

Sistema de gestión de un Minimarket desarrollado con Spring Boot. Expone una API REST para administrar productos, categorías, usuarios, carrito de compras, inventario y ventas, con **autenticación HTTP Basic** y **control de acceso basado en roles (RBAC)** aplicado sobre cada operación.

---

## Stack tecnológico

| Tecnología | Versión | Rol |
|---|---|---|
| Java | 17 | Lenguaje principal |
| Spring Boot | 3.4.1 | Framework web y DI |
| Spring Security | (BOM 3.4.1) | Autenticación y autorización RBAC |
| Spring Data JPA / Hibernate | (BOM 3.4.1) | Persistencia ORM |
| H2 Database | Runtime | Base de datos en memoria (dev/test) |
| JUnit 5 (Jupiter) | (BOM 3.4.1) | Framework de pruebas unitarias |
| Mockito | (BOM 3.4.1) | Mocks y stubs para pruebas |
| Spring Security Test | (BOM 3.4.1) | `@WithMockUser` para pruebas de autorización |
| SpringDoc OpenAPI | 2.7.0 | Documentación interactiva (Swagger UI) |
| JaCoCo | 0.8.11 | Reporte y control de cobertura (mínimo 80%) |
| Lombok | (BOM 3.4.1) | Reducción de boilerplate |
| Maven | 3.x | Gestión de dependencias y build |
| Docker / Compose | 24+ / v2 | Imagen reproducible y orquestación local |

> JUnit 5, Mockito y Spring Test vienen incluidos en `spring-boot-starter-test`. `spring-security-test` se declara explícitamente para habilitar `@WithMockUser` en los tests de controlador.

---

## Roles y permisos

| Rol | Crear/editar productos | Registrar movimientos de inventario | Generar ventas | Leer cualquier recurso |
|---|:---:|:---:|:---:|:---:|
| `ADMIN` | Si | Si | No | Si |
| `CAJERO` | No | Si | Si | Si |
| `CLIENTE` | No | No | No | Si |
| Sin auth | No | No | No | No (302) |

Las reglas se aplican en `SecurityConfig` mediante `requestMatchers` con `hasAuthority()` / `hasAnyAuthority()`. Las autoridades se mapean directamente desde `Rol.nombre` (sin prefijo `ROLE_`).

---

## Estructura del proyecto

```
Exp2_S6_grupo13_BackendII/
├── pom.xml
├── README.md
├── Dockerfile                                # Build multi-etapa JDK → JRE Alpine
├── docker-compose.yml                        # Orquestacion local (perfil dev)
├── .dockerignore
├── informe_tecnico_s6.md                     # Informe técnico S6 (autenticación y RBAC)
├── minimarket-plus.postman_collection.json   # Colección Postman importable (incluye carpeta Swagger UI)
└── src/
    ├── main/
    │   ├── java/com/minimarket/
    │   │   ├── MinimarketApplication.java
    │   │   ├── DataInitializer.java           # Carga inicial de roles, usuarios y datos de prueba
    │   │   ├── config/
    │   │   │   └── OpenApiConfig.java         # Configuracion Swagger / OpenAPI con esquema basicAuth
    │   │   ├── controller/
    │   │   │   ├── CarritoController.java      GET, POST, PUT, DELETE /api/carrito
    │   │   │   ├── CategoriaController.java    GET, POST, PUT, DELETE /api/categorias
    │   │   │   ├── DetalleVentaController.java GET, POST, PUT, DELETE /api/detalle-ventas
    │   │   │   ├── HolaMundoController.java    GET /public/hola (sin auth)
    │   │   │   ├── InventarioController.java   GET, POST, PUT, DELETE /api/inventario
    │   │   │   ├── ProductoController.java     GET, POST, PUT, DELETE /api/productos
    │   │   │   ├── UsuarioController.java      GET, POST, PUT, DELETE /api/usuarios
    │   │   │   └── VentaController.java        GET, POST /api/ventas
    │   │   ├── entity/
    │   │   │   ├── Carrito.java        (usuario, producto, cantidad)
    │   │   │   ├── Categoria.java      (nombre, productos[])
    │   │   │   ├── DetalleVenta.java   (venta, producto, cantidad, precio)
    │   │   │   ├── Inventario.java     (producto, cantidad, tipoMovimiento, fecha)
    │   │   │   ├── Producto.java       (nombre, precio, stock, categoria)
    │   │   │   ├── Rol.java            (nombre: ADMIN | CAJERO | CLIENTE)
    │   │   │   ├── Usuario.java        (username, password, roles[])
    │   │   │   └── Venta.java          (usuario, fecha, detalles[])
    │   │   ├── repository/             # Interfaces Spring Data JPA
    │   │   ├── security/
    │   │   │   ├── config/
    │   │   │   │   └── SecurityConfig.java        # Reglas RBAC por endpoint
    │   │   │   ├── model/
    │   │   │   │   ├── CustomUserDetails.java      # Implementa UserDetails
    │   │   │   │   └── LoginRequest.java
    │   │   │   ├── service/
    │   │   │   │   └── CustomUserDetailsService.java  # Carga usuario desde BD
    │   │   │   └── util/
    │   │   │       └── JwtUtil.java
    │   │   ├── dto/                    # Data Transfer Objects (records Java 17)
    │   │   │   ├── CategoriaRequest.java / CategoriaResponse.java
    │   │   │   ├── ProductoRequest.java / ProductoResponse.java
    │   │   │   ├── UsuarioRequest.java / UsuarioResponse.java
    │   │   │   ├── InventarioRequest.java / InventarioResponse.java
    │   │   │   ├── CarritoRequest.java / CarritoResponse.java
    │   │   │   ├── VentaRequest.java / VentaResponse.java
    │   │   │   └── DetalleVentaRequest.java / DetalleVentaResponse.java
    │   │   ├── service/                # Interfaces de servicio (findById retorna Optional<T>)
    │   │   └── service/impl/           # Implementaciones con inyección por constructor
    │   └── resources/
    │       ├── application.properties          # Nombre de app y perfil activo
    │       ├── application-dev.properties      # H2, h2-console, credenciales semilla
    │       └── application-prod.properties     # Plantilla producción con variables de entorno
    └── test/
        └── java/com/minimarket/
            ├── security/               # S6 — pruebas de autorización por rol
            │   ├── ProductoSecurityTest.java    (10 tests)
            │   ├── InventarioSecurityTest.java  (9 tests)
            │   ├── VentaSecurityTest.java       (7 tests)
            │   └── UsuarioAuthTest.java         (8 tests)
            ├── entity/                 # Pruebas de entidad (sin Spring context)
            │   ├── CarritoTest.java
            │   ├── CategoriaTest.java
            │   └── InventarioTest.java
            ├── service/                # Pruebas de servicio con Mockito
            │   ├── CarritoServiceTest.java
            │   ├── CategoriaServiceTest.java
            │   ├── DetalleVentaServiceTest.java
            │   ├── InventarioServiceTest.java
            │   ├── ProductoServiceTest.java
            │   ├── RolServiceTest.java
            │   ├── UsuarioServiceTest.java
            │   └── VentaServiceTest.java
            ├── controller/             # Pruebas de controlador con MockMvc
            │   ├── CarritoControllerTest.java
            │   ├── CategoriaControllerTest.java
            │   ├── DetalleVentaControllerTest.java
            │   ├── HolaMundoControllerTest.java
            │   ├── InventarioControllerTest.java
            │   ├── ProductoControllerTest.java
            │   ├── UsuarioControllerTest.java
            │   └── VentaControllerTest.java
            ├── MinimarketApplicationTests.java
            ├── UsuarioTest.java
            └── VentaTest.java
```

---

## Endpoints de la API

Todos los endpoints (salvo `/public/**` y documentación Swagger) requieren autenticación HTTP Basic. Los de escritura exigen un rol específico (ver tabla de roles arriba).

| Método | Ruta | Rol mínimo requerido |
|---|---|---|
| `GET` | `/public/hola` | Sin auth |
| `GET` | `/swagger-ui.html` / `/swagger-ui/**` | Sin auth (documentación interactiva) |
| `GET` | `/v3/api-docs` / `/v3/api-docs/**` | Sin auth (especificación OpenAPI) |
| `GET` | `/api/productos` | Cualquier usuario |
| `GET` | `/api/productos/{id}` | Cualquier usuario |
| `POST` | `/api/productos` | `ADMIN` |
| `PUT` | `/api/productos/{id}` | `ADMIN` |
| `DELETE` | `/api/productos/{id}` | `ADMIN` |
| `GET` | `/api/inventario` | Cualquier usuario |
| `GET` | `/api/inventario/{id}` | Cualquier usuario |
| `POST` | `/api/inventario` | `ADMIN` o `CAJERO` |
| `PUT` | `/api/inventario/{id}` | `ADMIN` o `CAJERO` |
| `DELETE` | `/api/inventario/{id}` | `ADMIN` o `CAJERO` |
| `GET` | `/api/ventas` | Cualquier usuario |
| `GET` | `/api/ventas/{id}` | Cualquier usuario |
| `POST` | `/api/ventas` | `CAJERO` |
| `GET/POST/PUT/DELETE` | `/api/usuarios/**` | Cualquier usuario autenticado |
| `GET/POST/PUT/DELETE` | `/api/categorias/**` | Cualquier usuario autenticado |
| `GET/POST/PUT/DELETE` | `/api/carrito/**` | Cualquier usuario autenticado |
| `GET/POST/PUT/DELETE` | `/api/detalle-ventas/**` | Cualquier usuario autenticado |

---

## Ejecución de la aplicación

### Opción 1 — Maven (desarrollo local)

```bash
# Levantar con el perfil dev (H2, h2-console habilitada)
./mvnw spring-boot:run
```

La consola H2 está disponible en `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:testdb`, usuario: `sa`, contraseña vacía).

### Opción 2 — Docker Compose (entorno reproducible)

```bash
# Construir imagen y levantar el contenedor (perfil dev por defecto)
docker compose up --build

# En segundo plano
docker compose up --build -d

# Detener
docker compose down
```

El contenedor expone el puerto `8080`. Las credenciales semilla se leen desde las variables de entorno definidas en `docker-compose.yml` y pueden sobreescribirse sin modificar código:

```bash
SEED_ADMIN_PASSWORD=miclave docker compose up --build
```

### Opción 3 — Imagen Docker manual

```bash
docker build -t minimarket .
docker run -p 8080:8080 -e SPRING_PROFILES_ACTIVE=dev minimarket
```

### Swagger UI

Con la aplicación en marcha, la documentación interactiva está disponible en:

- `http://localhost:8080/swagger-ui.html` — Interfaz Swagger UI
- `http://localhost:8080/v3/api-docs` — Especificación OpenAPI 3 en JSON

Para probar endpoints protegidos desde Swagger UI, hacer clic en **Authorize** e ingresar usuario y contraseña (HTTP Basic).

---

## Perfiles de Spring

| Perfil | Archivo | Uso |
|---|---|---|
| `dev` *(activo por defecto)* | `application-dev.properties` | H2 en memoria, h2-console habilitada, credenciales hardcodeadas como fallback |
| `prod` | `application-prod.properties` | Placeholders para base de datos externa y secretos via variables de entorno |

Las variables de entorno para producción son: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SEED_ADMIN_PASSWORD`, `SEED_CAJERO_PASSWORD`, `SEED_CLIENTE_PASSWORD`.

---

## Datos precargados al iniciar

`DataInitializer` carga automáticamente al arrancar el servidor (base H2 en memoria):

| Recurso | Datos creados |
|---|---|
| Roles | `ADMIN` (id=1), `CAJERO` (id=2), `CLIENTE` (id=3) |
| Usuarios | `admin` / `admin123`, `cajero` / `cajero123`, `cliente` / `cliente123` |
| Categorias | `Lacteos` (id=1), `Bebidas` (id=2) |
| Productos | `Leche Entera 1L` (id=1), `Pan Molde` (id=2), `Agua Mineral 1.5L` (id=3) |

Las contraseñas se almacenan con BCrypt. Al reiniciar el servidor, la base se recrea y `DataInitializer` vuelve a cargar todo desde cero.

Las contraseñas semilla son configurables via variables de entorno (sin modificar código):
- `SEED_ADMIN_PASSWORD` (default: `admin123`)
- `SEED_CAJERO_PASSWORD` (default: `cajero123`)
- `SEED_CLIENTE_PASSWORD` (default: `cliente123`)

---

## Ejecución de pruebas

```bash
# Ejecutar todas las pruebas unitarias e integración (164 tests)
./mvnw test

# Ejecutar pruebas y verificar cobertura >= 80%
./mvnw verify

# Ver reporte HTML de cobertura JaCoCo
open target/site/jacoco/index.html

```

Resultado actual: **164 tests — 0 fallos — BUILD SUCCESS** | **54/54 pruebas de integración pasando**

El reporte JaCoCo se genera automáticamente en `target/site/jacoco/index.html` tras `./mvnw test`.

---

## Colección Postman

El archivo `minimarket-plus.postman_collection.json` incluye todos los endpoints listos para importar.

**Importar:** Postman → Import → seleccionar el archivo.

Variables preconfiguradas: `base_url`, `admin_user/pass`, `cajero_user/pass`, `cliente_user/pass`. Actualízalas con las credenciales reales de la base de datos.

Los requests de control de acceso están diseñados para recibir **403 Forbidden** y documentan las restricciones de seguridad implementadas.

La colección incluye la carpeta **Swagger UI** con dos requests:
- `GET /swagger-ui.html` — acceso a la interfaz interactiva
- `GET /v3/api-docs` — descarga de la especificación OpenAPI 3 en JSON

Los bodies de POST/PUT usan formato DTO con IDs de relaciones. Ejemplos:

```json
// POST /api/productos
{ "nombre": "Leche Entera 1L", "precio": 1200.0, "stock": 50, "categoriaId": 1 }

// POST /api/inventario
{ "productoId": 1, "cantidad": 30, "tipoMovimiento": "Entrada", "fechaMovimiento": 1735689600000 }

// POST /api/usuarios
{ "username": "operador", "password": "clave123", "roleIds": [2] }

// POST /api/ventas
{ "usuarioId": 2, "fecha": 1735689600000 }
```

---

## Organización de pruebas por capa

### Seguridad — `src/test/java/com/minimarket/security/` *(S6)*

Pruebas de integración con `@WebMvcTest` + `@WithMockUser(authorities="…")` que verifican el cumplimiento de las reglas RBAC. Cada test simula un rol específico y valida el código HTTP resultante (`200`, `403` o `302`).

| Clase | Tests | Qué verifica |
|---|:---:|---|
| `ProductoSecurityTest` | 10 | Solo `ADMIN` puede crear/editar/eliminar productos |
| `InventarioSecurityTest` | 9 | `ADMIN` y `CAJERO` registran movimientos; `CLIENTE` recibe 403 |
| `VentaSecurityTest` | 7 | Solo `CAJERO` genera ventas; `ADMIN` y `CLIENTE` reciben 403 |
| `UsuarioAuthTest` | 8 | Auth válida/inválida, autoridades por rol, BCrypt |

### Capa de entidad — `src/test/java/com/minimarket/entity/`

Pruebas unitarias puras (sin contexto Spring). Verifican lógica de dominio, getters/setters y relaciones.

| Clase | Pruebas destacadas |
|---|---|
| `CarritoTest` | `agregarProducto()` con stock suficiente, insuficiente y exacto |
| `InventarioTest` | Campos de movimiento no nulos, relación producto-inventario |
| `CategoriaTest` | Getters/setters básicos |

### Capa de servicio — `src/test/java/com/minimarket/service/`

Pruebas con **Mockito** (`@ExtendWith(MockitoExtension.class)`). El repositorio se reemplaza por un mock; se verifica que el servicio delega correctamente en cada operación CRUD.

### Capa de controlador — `src/test/java/com/minimarket/controller/`

Pruebas con **MockMvc** y `@WebMvcTest`. Validan códigos HTTP y respuestas JSON para las operaciones CRUD. Los tests de escritura usan `@WithMockUser(authorities="…")` con el rol apropiado. Los bodies de POST/PUT usan formato DTO (IDs de relaciones en lugar de objetos anidados), y cada test mock también los servicios extra que cada controlador necesita para resolver FKs.

---

## Trazabilidad de pruebas S4 → S5 → S6

### Semana 4 — Base de pruebas

| Prueba | Clase | Descripción |
|---|---|---|
| `testSetYGetId` … `testCarritoVacio` | `CarritoTest` | Pruebas básicas de entidad |
| `testSetYGetId` … `testInventarioVacio` | `InventarioTest` | Pruebas básicas de entidad |
| `findAll_devuelveListado` … `findByUsuarioId` | `CarritoServiceTest` | CRUD de servicio con Mockito |
| `findAll_devuelveListado` … `findByProductoId` | `InventarioServiceTest` | CRUD de servicio con Mockito |
| `listar_devuelve200` … `eliminar_noExistente_devuelve404` | `CarritoControllerTest` | Endpoints REST con MockMvc |
| `listar_devuelve200` … `eliminar_noExistente_devuelve404` | `InventarioControllerTest` | Endpoints REST con MockMvc |

### Semana 5 — Lógica de negocio y relaciones

| # | Prueba | Clase | Requisito |
|---|---|---|---|
| 1 | `testAgregarProductoConStockSuficiente` | `CarritoTest` | Disponibilidad de stock |
| 2 | `testAgregarProductoSinStockSuficiente` | `CarritoTest` | Disponibilidad de stock |
| 3 | `testAgregarProductoConStockExacto` | `CarritoTest` | Caso límite de stock |
| 4 | `testUsuarioAsociadoAlCarritoEsCorrecto` | `CarritoTest` | Relación Producto-Usuario |
| 5 | `testCamposMovimientoNoSonNulosNiVacios` | `InventarioTest` | Información de Movimiento |
| 6 | `testTipoMovimientoNoEsVacio` | `InventarioTest` | Información de Movimiento |
| 7 | `testProductoAsociadoAlInventarioEsCorrecto` | `InventarioTest` | Relación Producto-Inventario |

### Semana 6 — Autenticación y control de acceso por roles *(nuevo)*

| # | Prueba | Clase | Requisito |
|---|---|---|---|
| 1 | `adminPuedeCrearProducto` | `ProductoSecurityTest` | Solo ADMIN modifica productos |
| 2 | `clienteNoPuedeCrearProducto` | `ProductoSecurityTest` | CLIENTE denegado → 403 |
| 3 | `cajeroNoPuedeCrearProducto` | `ProductoSecurityTest` | CAJERO denegado → 403 |
| 4 | `adminPuedeActualizarProducto` | `ProductoSecurityTest` | Solo ADMIN modifica productos |
| 5 | `clienteNoPuedeActualizarProducto` | `ProductoSecurityTest` | CLIENTE denegado → 403 |
| 6 | `cajeroNoPuedeActualizarProducto` | `ProductoSecurityTest` | CAJERO denegado → 403 |
| 7 | `adminPuedeEliminarProducto` | `ProductoSecurityTest` | Solo ADMIN elimina productos |
| 8 | `clienteNoPuedeEliminarProducto` | `ProductoSecurityTest` | CLIENTE denegado → 403 |
| 9 | `clientePuedeLeerProductos` | `ProductoSecurityTest` | Lectura libre para autenticados |
| 10 | `sinAutenticacionNoPuedeLeer` | `ProductoSecurityTest` | Sin auth → 302 |
| 11 | `cajeroRegistraEntradaInventario` | `InventarioSecurityTest` | CAJERO puede registrar movimientos |
| 12 | `adminRegistraMovimientoInventario` | `InventarioSecurityTest` | ADMIN puede registrar movimientos |
| 13 | `clienteNoPuedeRegistrarMovimiento` | `InventarioSecurityTest` | CLIENTE denegado → 403 |
| 14 | `cajeroActualizaMovimiento` | `InventarioSecurityTest` | CAJERO puede actualizar movimientos |
| 15 | `clienteNoPuedeActualizarMovimiento` | `InventarioSecurityTest` | CLIENTE denegado → 403 |
| 16 | `adminPuedeEliminarMovimiento` | `InventarioSecurityTest` | ADMIN puede eliminar movimientos |
| 17 | `clienteNoPuedeEliminarMovimiento` | `InventarioSecurityTest` | CLIENTE denegado → 403 |
| 18 | `cualquierAutenticadoPuedeLeer` | `InventarioSecurityTest` | Lectura libre para autenticados |
| 19 | `sinAutenticacionNoPuedeLeer` | `InventarioSecurityTest` | Sin auth → 302 |
| 20 | `cajeroGeneraVenta` | `VentaSecurityTest` | Solo CAJERO genera ventas |
| 21 | `adminNoPuedeGenerarVenta` | `VentaSecurityTest` | ADMIN denegado → 403 |
| 22 | `clienteNoPuedeGenerarVenta` | `VentaSecurityTest` | CLIENTE denegado → 403 |
| 23 | `cajeroVentaReflejaFechaYId` | `VentaSecurityTest` | Venta generada contiene datos correctos |
| 24 | `cualquierAutenticadoPuedeLeerVentas` | `VentaSecurityTest` | Lectura libre para autenticados |
| 25 | `adminPuedeLeerVentas` | `VentaSecurityTest` | ADMIN puede leer ventas |
| 26 | `sinAutenticacionNoPuedeLeer` | `VentaSecurityTest` | Sin auth → 302 |
| 27 | `autenticacionValida_cargaUsuario` | `UsuarioAuthTest` | Auth válida carga UserDetails |
| 28 | `autenticacionInvalida_lanzaExcepcion` | `UsuarioAuthTest` | Usuario inexistente → UsernameNotFoundException |
| 29 | `usuarioConRolAdmin_tieneAutoridad` | `UsuarioAuthTest` | Autoridad ADMIN presente |
| 30 | `usuarioConRolCajero_tieneAutoridad` | `UsuarioAuthTest` | Autoridad CAJERO presente |
| 31 | `usuarioConRolCliente_tieneAutoridad` | `UsuarioAuthTest` | Autoridad CLIENTE presente |
| 32 | `usuarioConMultiplesRoles_tieneTodasLasAutoridades` | `UsuarioAuthTest` | Múltiples roles cargados correctamente |
| 33 | `passwordEncoderCodificaCorrectamente` | `UsuarioAuthTest` | BCrypt encode + matches |
| 34 | `passwordEncoderRechazaContrasenaIncorrecta` | `UsuarioAuthTest` | BCrypt rechaza contraseña incorrecta |

---

## Decisiones técnicas

### RBAC con `hasAuthority()` en lugar de `hasRole()`
`CustomUserDetails` mapea `Rol.nombre` directamente a `SimpleGrantedAuthority` sin agregar el prefijo `ROLE_`. Por eso se usa `hasAuthority("ADMIN")` en `SecurityConfig` y `@WithMockUser(authorities="ADMIN")` en los tests, en lugar de las variantes `hasRole`/`roles` que esperan el prefijo.

### `agregarProducto()` como método de dominio en `Carrito`
La validación de stock se colocó en la entidad `Carrito` siguiendo el principio de **Rich Domain Model**: la entidad encapsula sus propias invariantes de negocio, haciéndolas testeables sin necesidad de levantar contexto Spring.

### `DaoAuthenticationProvider` registrado directamente en el filtro chain

En Spring Security 6, cuando se define un `SecurityFilterChain` personalizado, el `AuthenticationManager` global no se conecta automáticamente al mecanismo de HTTP Basic. Para que `CustomUserDetailsService` y `BCryptPasswordEncoder` sean usados efectivamente, el `DaoAuthenticationProvider` se construye y se registra mediante `http.authenticationProvider(provider)` dentro del propio `securityFilterChain()`, en lugar de exponerlo como `@Bean` separado.

### DTOs como capa de presentación (Data Transfer Objects)

Todos los controladores aceptan objetos `*Request` (Java records) en lugar de entidades JPA directamente, y retornan objetos `*Response` en lugar de exponer la entidad al cliente. Cada response DTO tiene un método estático `from(Entity)` que realiza el mapeo. Los request DTOs expresan relaciones mediante IDs (p. ej. `categoriaId: 1`) en lugar de objetos anidados; el controlador los resuelve llamando al servicio correspondiente antes de guardar.

Beneficios concretos: (1) `UsuarioResponse` omite el campo `password`, eliminando el riesgo de exponer hashes BCrypt en la API; (2) los DTOs son planos y no generan ciclos de serialización, haciendo `@JsonIgnore` innecesario en la respuesta — aunque se mantiene en las entidades JPA por compatibilidad con contextos que las serialicen directamente; (3) `UsuarioController` codifica el password con `BCryptPasswordEncoder` al crear o actualizar, corrigiendo una omisión previa.

### `@JsonIgnore` en relaciones inversas de JPA para evitar ciclos de serialización

Las colecciones `@OneToMany` en el lado "uno" de la relación (p. ej. `Categoria.productos`, `Venta.detalles`, `Rol.usuarios`) se anotan con `@JsonIgnore`. Sin esto, Jackson intenta serializar la colección, que a su vez serializa cada entidad hija con su referencia de vuelta al padre, generando un ciclo infinito que termina en `StackOverflowError`. La colección sigue siendo funcional en JPA; solo se excluye de la respuesta JSON. Con la capa de DTOs este problema deja de afectar las respuestas del API, pero la anotación se mantiene como salvaguarda.

### `Optional<T>` como tipo de retorno estándar en la capa de servicio

Todos los métodos `findById` de las interfaces de servicio retornan `Optional<T>` en lugar de `T` nullable. Los controladores aplican el patrón funcional `.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build())`, eliminando bloques `if (obj == null)` y haciendo explícita la ausencia de valor. El caso `DELETE` requiere el tipo testigo `.<ResponseEntity<Void>>map(...)` para que el compilador infiera correctamente el genérico.

### Inyección por constructor en servicios y controladores

Todos los `@Service` y `@RestController` usan inyección por constructor con campos `private final`. Esto hace las dependencias obligatorias, explícitas y testeables con Mockito `@InjectMocks` sin necesidad de `@Autowired`.

### `@MockitoBean` en pruebas de seguridad nuevas
Las 4 clases de test de S6 usan `@MockitoBean` (disponible desde Spring Boot 3.4.0) en lugar del `@MockBean` deprecado que usan los tests de semanas anteriores.

### H2 en memoria para pruebas
Se usa `jdbc:h2:mem:testdb` para evitar dependencias externas en CI. La base se recrea con cada ejecución, garantizando aislamiento entre corridas.

### `@WebMvcTest` para pruebas de controlador y seguridad
Levanta solo la capa web sin JPA ni servicios reales, reduciendo el tiempo de inicio y el acoplamiento entre capas.
