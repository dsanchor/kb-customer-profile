# Integraciones externas

## 1) Inventario de integraciones

| Sistema | Tipo | Propósito | Modelo de autenticación | Criticidad | Evidencia |
|---------|------|-----------|-------------------------|------------|-----------|
| API REST entrante `/api/v1/customers` | API (HTTP/JSON) | Crear, consultar y actualizar compliance de clientes | Ninguno configurado | Alta (según uso) [ASK USER] | api/CustomerController.java:20-21 |
| Base de datos H2 (fichero) | Base de datos embebida | Almacenar la tabla `customers` | Usuario/contraseña por defecto de Spring Boot [TODO] | Alta (según uso) [ASK USER] | src/main/resources/application.properties:3 |

No se han encontrado clientes HTTP salientes (`RestTemplate`, `WebClient`, `HttpClient`, `RestClient` o Feign), colas de mensajes, ni servicios externos en `src/` ni en `pom.xml`.

## 2) Almacenes de datos

| Almacén | Rol | Capa de acceso | Riesgo principal | Evidencia |
|---------|-----|----------------|------------------|-----------|
| H2 en fichero `./data/customer-profile` | Persistencia de `Customer` | `CustomerRepository` (repository/CustomerRepository.java:6) | Ruta relativa al directorio de arranque; esquema con `ddl-auto=update` | application.properties:3-4 |
| Tabla `customers` | Entidad `Customer` | JPA (`@Table`) | `version` y `createdAt` se almacenan; sin índices adicionales declarados | domain/Customer.java:12-13, 35-38 |
| H2 en memoria `customers-test` | Solo tests | `@SpringBootTest` | Persiste dentro de la JVM por `DB_CLOSE_DELAY=-1` | src/test/java/com/example/bank/customer/CustomerApiTest.java:15 |

## 3) Secretos y credenciales

- Fuentes de credenciales: ninguna definida en el repositorio.
- Comprobación de credenciales en código: no hay contraseñas ni tokens en `application.properties`, `pom.xml` ni `src/`.
- Rotación o ciclo de vida: no aplica en el repositorio. [TODO] Confirmar cómo se gestiona la contraseña de la base de datos en despliegue.

## 4) Fiabilidad y comportamiento ante fallos

- Reintentos (retry/backoff): ninguno implementado.
- Timeouts: no configurados. El repositorio no define timeouts de conexión ni de base de datos.
- Circuit breaker o fallback: ninguno.

## 5) Observabilidad de integraciones

- Logging alrededor de llamadas externas: no. No hay logs en `src/` (ver CONVENTIONS.md).
- Métricas o trazas: no. No hay actuator ni micrometer en `pom.xml`.
- Brechas de visibilidad: fallos de base de datos, latencia de consultas y errores de validación no quedan registrados por la aplicación. [ASK USER] ¿Qué observabilidad se requiere?

## 6) Evidencia

- pom.xml:7-10 (dependencias web, JPA, validación y H2)
- src/main/resources/application.properties:2-5
- src/main/java/com/example/bank/customer/api/CustomerController.java:20-46
- src/main/java/com/example/bank/customer/repository/CustomerRepository.java:6
- src/test/java/com/example/bank/customer/CustomerApiTest.java:15
- Salida del scan, sección CONTAINERS & SECURITY (sin configuración de seguridad ni contenedores)
