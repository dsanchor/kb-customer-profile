# Patrones de test

## 1) Stack de test y comandos

- Framework principal: JUnit 5 (`org.junit.jupiter.api.Test`, CustomerApiTest.java:8) con Spring Boot Test (`spring-boot-starter-test`, pom.xml:11).
- Herramientas de aserción y mocking: MockMvc con `status()` y `jsonPath()` (CustomerApiTest.java:4-5, 24-26). No se usa Mockito de forma explícita.
- Comandos (no ejecutados en este análisis):

```bash
# [TODO] verificar: todos los tests
mvn -B test

# Solo unitarios: no aplica, no hay tests unitarios en el repositorio
# Solo integración: el único test existente es de integración
mvn -B test -Dtest=CustomerApiTest

# [TODO] cobertura: no hay JaCoCo configurado
```

## 2) Estructura de tests

- Ubicación: `src/test/java/com/example/bank/customer/CustomerApiTest.java`. Mismo paquete que el código principal.
- Convención de nombres: `*Test`.
- Configuración de test: `@SpringBootTest(properties = ...)` y `@AutoConfigureMockMvc` en la propia clase (CustomerApiTest.java:15-16). No hay `application-test.properties` ni clases de setup compartidas.

## 3) Matriz de alcance

| Alcance | Cubierto | Objetivo típico | Notas |
|---------|----------|-----------------|-------|
| Unitario | No | `CustomerService`, `Customer` | No hay tests unitarios |
| Integración | Sí | API REST + servicio + JPA + H2 | `CustomerApiTest` (un método) |
| E2E | No | Flujos de usuario completos | No hay |

Casos cubiertos por `createsAndRetrievesCustomer` (CustomerApiTest.java:21-26):
- `POST` válido responde 201 (línea 23-24).
- `GET` por id responde 200 y `kycStatus` = `VERIFIED` (líneas 25-26).

Casos sin cobertura:
- 409 por id duplicado (`CustomerService.java:18`).
- 404 en `GET` y en `PUT` para id inexistente (`CustomerService.java:24`).
- 400 por validación de entrada (`CustomerController.java:24-30`).
- `PUT /{id}/compliance` (`CustomerController.java:44-46`).

## 4) Estrategia de mocking y aislamiento

- Aproximación principal: no hay mocks. La aplicación completa se levanta con H2 en memoria (`jdbc:h2:mem:customers-test;DB_CLOSE_DELAY=-1`, CustomerApiTest.java:15).
- Garantías de aislamiento: no hay limpieza entre tests. El test usa el id fijo `C100`. Si se añaden tests que creen el mismo id en el mismo contexto, pueden fallar por el 409 de `CustomerService.java:18`. [TODO] confirmar al añadir tests.
- Fallo habitual en estos tests: un cambio de esquema o de validación rompe el contexto completo, no solo el caso afectado.

## 5) Cobertura y señales de calidad

- Herramienta de cobertura y umbral: no configurados. [TODO]
- Cobertura actual: [TODO] no medida.
- Brechas conocidas: un único test; sin pruebas de errores ni de `PUT`; sin tests unitarios del dominio.

## 6) Evidencia

- pom.xml:11 (`spring-boot-starter-test`) y pom.xml:13 (plugin Maven, sin configuración de surefire)
- src/test/java/com/example/bank/customer/CustomerApiTest.java:8-26
- src/main/resources/application.properties:3 (base de datos de la configuración principal, distinta de la de test)
- Salida del scan, sección PERFORMANCE & TESTING (sin configuraciones de rendimiento ni cobertura)
