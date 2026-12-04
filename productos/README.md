# Microservicio de productos - Mokafeteria

Spring Boot 4.1 · Java 21 · MySQL · Spring Security (JWT) · Swagger (springdoc)

## Ejecutar
1. MySQL levantado en `localhost:3306` (la base `db_productos_vm` se crea sola).
2. `./mvnw spring-boot:run`  ->  http://localhost:8082
3. Swagger: http://localhost:8082/swagger-ui.html
4. Al primer arranque se cargan 5 categorias y 8 productos.

## Pruebas y cobertura
`./mvnw test`  ->  reporte JaCoCo en `target/site/jacoco/index.html`

## Modelo de datos
`CATEGORIA (1) ──< (N) PRODUCTO`   (tablas `categorias` y `productos`)

## Endpoints (`/api/v1`)
| Metodo | Ruta | Acceso |
|---|---|---|
| GET | /productos , /productos?categoria=cafes , /productos/{id} | Publico |
| GET | /productos/buscar?nombre= , /productos/rango-precio?min=&max= | Publico |
| GET | /productos/stock-bajo?limite=5 | ADMIN, VENDEDOR |
| POST | /productos/add | ADMIN |
| PUT | /productos/{id} | ADMIN |
| DELETE | /productos/{id} | ADMIN |
| POST | /productos/{id}/descontar?cantidad=n | Autenticado |
| GET | /categorias , /categorias/{id} | Publico |
| POST | /categorias/add | ADMIN |
| PUT | /categorias/{id} | ADMIN |
| DELETE | /categorias/{id} | ADMIN (409 si tiene productos) |

## Seguridad
Este servicio solo **verifica** tokens JWT (HS256). Los emite el microservicio de usuarios, que debe:
- firmar con el mismo secreto que `jwt.secret` (variable de entorno `JWT_SECRET`, minimo 32 caracteres),
- incluir el claim `role` con el valor `ADMIN`, `VENDEDOR` o `CLIENTE`,
- incluir `exp` (fecha de expiracion).

Sin token -> 401. Token valido pero rol sin permiso -> 403.
