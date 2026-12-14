# Level-Up Gamer — Backend (Spring Boot)

API REST versionada (`/api/v1`) con Spring Boot 3.3, Spring Data JPA (MySQL), Spring Security + JWT y Swagger.

## Modelo de datos
`USUARIO` → `BOLETA` → `DETALLE_BOLETA` ← `PRODUCTO` ← `CATEGORIA` (según la Figura 1 del Anexo 1).

## Ejecutar
**Con MySQL** (por defecto, la BD `levelup_gamer` se crea sola):
```bash
export DB_USER=root DB_PASSWORD=tu_clave      # opcional: DB_URL, JWT_SECRET, CORS_ORIGINS
mvn spring-boot:run
```
**Sin MySQL (H2 en memoria, pago siempre aprobado):**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```
- Swagger: http://localhost:8080/swagger-ui.html (botón *Authorize* → pegar el token del login)
- Tests: `mvn test`

## Usuarios de prueba (se crean al iniciar)
| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | admin.levelup@gmail.com | admin |
| VENDEDOR | vendedor.levelup@gmail.com | vendedor |
| CLIENTE | cliente.levelup@gmail.com | cliente |
| CLIENTE (Duoc, 20% dto.) | estudiante@duoc.cl | 1234 |

## Permisos por rol
| Recurso | Público | CLIENTE | VENDEDOR | ADMIN |
|---|---|---|---|---|
| GET productos / categorías | ✔ | ✔ | ✔ | ✔ |
| POST/PUT/DELETE productos y categorías | | | | ✔ |
| GET /boletas (lista de órdenes) | | | ✔ | ✔ |
| GET /boletas/{n} | | solo las suyas | ✔ | ✔ |
| POST /boletas/checkout, GET /boletas/mias | | ✔ | ✔ | ✔ |
| /usuarios (CRUD) | | | | ✔ |

## Seguridad: tokens JWT
- `POST /api/v1/auth/login` devuelve un **token de acceso** (15 min) y un **token de renovación** (7 días).
- El token de acceso se envía en cada petición (`Authorization: Bearer ...`).
- Cuando el de acceso vence, `POST /api/v1/auth/refresh` entrega un par nuevo. El token de renovación **no** sirve como token de acceso, ni al revés (claim `typ`).
- Duraciones configurables con `JWT_EXPIRATION_MS` y `JWT_REFRESH_EXPIRATION_MS`.

## Reglas de validación (requisitos del cliente)
RUN 7 a 9 caracteres sin puntos ni guion con dígito verificador válido · correo máx. 100 y solo `@duoc.cl`, `@profesor.duoc.cl`, `@gmail.com` · contraseña 4 a 10 · nombre máx. 50 · apellidos máx. 100 · dirección obligatoria máx. 300 · fecha de nacimiento opcional (mayor de 18 si se informa) ·
producto: código mín. 3, nombre máx. 100, descripción opcional máx. 500, precio ≥ 0 con decimales (0 = FREE), stock entero ≥ 0, stock crítico opcional.

> **Importante al actualizar:** el modelo de datos cambió (usuario y producto). Si ya tenías la base `levelup_gamer` creada con la versión anterior, elimínala (`DROP DATABASE levelup_gamer;`) para que se cree de nuevo con los datos iniciales.
