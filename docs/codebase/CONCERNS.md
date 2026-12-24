# Problemas conocidos del código

Análisis sobre `f69ea215bb8a6c4149ee4449bc547bf6aa120230`. Solo se incluyen hallazgos verificables en el código o en la salida del scan.

## 1) Riesgos principales (priorizados)

| Severidad | Problema | Evidencia | Impacto | Acción sugerida |
|-----------|----------|-----------|---------|-----------------|
| Alta | Sin autenticación ni autorización en la API | pom.xml (sin starter de seguridad); api/CustomerController.java:35-46 | Cualquier cliente que alcance el puerto 8101 puede crear, consultar y cambiar estados de cumplimiento | [ASK USER] ¿Qué control de acceso se requiere? Añadir Spring Security |
| Alta | `PUT /{id}/compliance` permite cualquier combinación de estados sin reglas de transición | domain/Customer.java:52-56; service/CustomerService.java:27-31; api/CustomerController.java:44-46 | Un cliente puede pasar a `CLOSED` (estado) o a `EXPIRED` (KYC) sin validaciones ni trazabilidad | [ASK USER] ¿Qué transiciones son válidas? Añadir validación en el dominio |
| Media | Sin auditoría ni logs de cambios de compliance | Sin `Logger` en src/ (ver CONVENTIONS.md) | No hay registro de quién cambió qué | [ASK USER] ¿Qué auditoría se requiere? |
| Media | Entidad JPA expuesta como respuesta de la API | api/CustomerController.java:36, 42, 45-46 | Acopla contrato y persistencia; expone `version` y `createdAt` | Introducir DTO de respuesta |
| Media | Comprobación no atómica antes de insertar | service/CustomerService.java:18-19 | Dos peticiones concurrentes con el mismo `id` pueden competir; comportamiento no probado [TODO] | Confiar en la restricción de clave primaria y capturar la excepción, o usar bloqueo. Probar |
| Media | Conflictos de bloqueo optimista sin manejador | domain/Customer.java:37-38; service/CustomerService.java:27-31 | Un `OptimisticLockException` por actualización concurrente no tiene manejador. Respuesta por defecto de Spring [TODO] verificar | Manejador de errores específico (409) |
| Baja | Sin manejador global de errores | No hay `@ControllerAdvice` en src/ | Respuestas de error no uniformes | Añadir `@RestControllerAdvice` |

## 2) Deuda técnica

| Elemento | Por qué existe | Dónde | Riesgo si se ignora | Corrección sugerida |
|----------|----------------|-------|---------------------|---------------------|
| Esquema con `ddl-auto=update` y sin herramienta de migración | Configuración de arranque rápido | application.properties:4; pom.xml (sin Flyway ni Liquibase) | Cambios de esquema no controlados en la base de datos | Añadir Flyway o Liquibase [ASK USER] |
| Base de datos H2 en fichero relativo | Configuración local | application.properties:3 | Ruta dependiente del directorio de arranque; no apta para varias instancias | [ASK USER] ¿Cuál es la base de datos de destino? |
| Sin lint ni formato configurados | No hay ficheros de configuración | Raíz del repositorio (scan: LINTING) | Estilo inconsistente a medida que crece el código | Añadir formateador y linter |
| Un único test de integración | Cobertura inicial | src/test/java/com/example/bank/customer/CustomerApiTest.java | Regresiones no detectadas en errores, `PUT` y validación | Ampliar tests (ver TESTING.md) |
| Sin CI de build ni test | Los dos workflows generan o publican documentación; ninguno ejecuta `mvn` ni tests | .github/workflows/generate-codebase-knowledge.md; .github/workflows/publish-codebase-docs.yml | No hay verificación automática del código | [ASK USER] ¿Se requiere CI de build y test? |

Los TODO/FIXME/HACK del scan (salida del scan, sección TODO) proceden de `.github/skills/acquire-codebase-knowledge/scripts/scan.py`, no del código de la aplicación. En `src/` no hay ninguno.

## 3) Riesgos de seguridad

| Riesgo | Categoría OWASP | Evidencia | Mitigación actual | Brecha |
|--------|-----------------|-----------|-------------------|--------|
| Endpoints sin autenticación ni autorización | A01 Control de acceso roto / A07 Fallos de autenticación | pom.xml; api/CustomerController.java:35-46 | Ninguna | Sin seguridad configurada |
| Validación de entrada | A03 Inyección (parcial) | api/CustomerController.java:24-30 | `@NotBlank`, `@Size`, `@Pattern`, `@NotNull` | Los estados se validan como enum, pero no hay validación de transiciones |
| Mensajes de error | A05 Configuración insegura (parcial) | service/CustomerService.java:18, 24 | Mensajes fijos y sin datos internos | Sin `server.error.*` configurado. [TODO] confirmar qué campos devuelve Spring Boot en producción |
| Limitación de tasa | N/A | Ninguna | Ninguna | Sin limitación de peticiones |
| Transporte cifrado | N/A | application.properties | Ninguna configuración TLS | [TODO] depende del despliegue |

## 4) Rendimiento y escalado

| Preocupación | Evidencia | Síntoma actual | Riesgo de escalado | Mejora sugerida |
|--------------|-----------|----------------|--------------------|-----------------|
| Base de datos en fichero H2 | application.properties:3 | Una sola instancia accede al fichero | No escala horizontalmente | Base de datos compartida [ASK USER] |
| Sin paginación ni listado | api/CustomerController.java (solo GET por id) | No hay consultas masivas | Bajo riesgo actual | Añadir paginación si se requiere listado |
| Consulta por id simple | service/CustomerService.java:24 | Una consulta por `findById` | Sin N+1 detectado | Ninguna inmediata |

## 5) Áreas frágiles o de alto churn

- Historial de Git: el clon es superficial (`git rev-parse --is-shallow-repository` = `true`) y solo expone un commit (`f69ea21`). No hay historial suficiente para medir churn; el scan marca cada fichero con 1 cambio en 90 días.
- Áreas sensibles por concentración de reglas (criterio de lectura, no de churn): `domain/Customer.java` (transiciones y estados) y `service/CustomerService.java` (existencia y transacciones).
- Estrategia de cambio segura: añadir tests de error y de `PUT` antes de modificar `CustomerService` o `Customer`.

## 6) Preguntas `[ASK USER]`

1. [ASK USER] ¿Cuál es el objetivo funcional del servicio? No se han encontrado README, PRD, TRD, ROADMAP, SPEC ni DESIGN.
2. [ASK USER] ¿Qué control de acceso (autenticación y roles) se requiere para la API?
3. [ASK USER] ¿Qué transiciones de `Status`, `KycStatus` y `RiskLevel` son válidas en `PUT /{id}/compliance`?
4. [ASK USER] ¿Qué auditoría o logging se requiere para los cambios de compliance, y qué datos no deben registrarse?
5. [ASK USER] ¿La base H2 en fichero es el almacenamiento definitivo? ¿Se requiere una herramienta de migración en lugar de `ddl-auto=update`?
6. [ASK USER] ¿El contrato de la API debe seguir devolviendo la entidad JPA, o se requieren DTO de respuesta?
7. [ASK USER] ¿Se requiere CI que ejecute build y test? ¿Qué formateador o linter se desea?
8. [ASK USER] ¿El formato de `id` (`[A-Za-z0-9_-]{1,40}`, CustomerController.java:24) es intencionado y debe mantenerse?
9. [ASK USER] ¿Qué documentos de `docs/codebase/` deben publicarse? El workflow publica ARCHITECTURE, CONVENTIONS, INTEGRATIONS, STACK y STRUCTURE (.github/workflows/publish-codebase-docs.yml:59-65); no publica CONCERNS.md ni TESTING.md.

## 7) Evidencia

- Salida del scan: secciones CODE METRICS, TODO / FIXME / HACK, GIT RECENT COMMITS, HIGH-CHURN FILES, LINTING y CONTAINERS & SECURITY
- src/main/java/com/example/bank/customer/api/CustomerController.java:24-46
- src/main/java/com/example/bank/customer/service/CustomerService.java:18-31
- src/main/java/com/example/bank/customer/domain/Customer.java:37-38, 52-56
- src/main/resources/application.properties:3-5
- pom.xml (ausencia de seguridad, migraciones y cobertura)
