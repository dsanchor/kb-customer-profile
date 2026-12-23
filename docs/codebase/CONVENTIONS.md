# Convenciones de código

## 1) Reglas de nombrado

| Elemento | Regla observada | Ejemplo | Evidencia |
|----------|-----------------|---------|-----------|
| Ficheros | `PascalCase.java`, igual que el tipo público | `CustomerController.java` | src/main/java/com/example/bank/customer/api/CustomerController.java |
| Métodos | `camelCase`, verbos de acción | `create`, `get`, `updateCompliance` | service/CustomerService.java:17, 23, 28 |
| Tipos | `PascalCase`. Los DTO son `record` anidados en el controlador | `CreateCustomer`, `ComplianceUpdate` | api/CustomerController.java:23, 29 |
| Constantes de enum | `UPPER_CASE` | `ACTIVE`, `SUSPENDED`, `CLOSED` | domain/Customer.java:15-17 |
| Propiedades de configuración | Notación con puntos y guiones | `spring.jpa.open-in-view` | src/main/resources/application.properties:5 |
| Clases de test | Sufijo `Test` | `CustomerApiTest` | src/test/java/com/example/bank/customer/CustomerApiTest.java:17 |

No hay variables de entorno definidas por el proyecto (ver STACK.md).

## 2) Formato y linting

- Formateador: no configurado. No hay `.editorconfig` ni fichero de formato en la raíz. [ASK USER] ¿Se desea adoptar un formateador?
- Linter: no configurado. [TODO] Sin checkstyle, spotless ni PMD en `pom.xml`.
- Reglas más relevantes observadas (no impuestas por herramienta):
  - Sin imports con comodín (`*`) en `src/`.
  - Imports ordenados alfabéticamente en los ficheros revisados (p. ej. `CustomerController.java:3-18`).
- Comandos de ejecución: ninguno de formato o lint. [TODO]

## 3) Convenciones de imports y módulos

- Orden de imports: los imports estáticos van primero en el test (`CustomerApiTest.java:3-6`). En el código principal, los imports de `com.example`, `jakarta`, `java` y `org.springframework` aparecen en ese orden.
- Política de alias o relativos: no aplica. Java no usa alias.
- Barrel exports: no aplica.

## 4) Convenciones de errores y logging

- Estrategia de errores por capa:
  - Servicio: lanza `ResponseStatusException` con `HttpStatus.CONFLICT` o `NOT_FOUND` (service/CustomerService.java:18, 24).
  - API: validación por anotaciones en los `record` de entrada (api/CustomerController.java:24-30). No hay `@ControllerAdvice`.
- Logging: no hay uso de `Logger`, `System.out` ni `System.err` en `src/`. [TODO] Confirmar si se requiere logging.
- Redacción de datos sensibles: no hay reglas definidas ni logs que redactar. [ASK USER] ¿Qué datos de cliente no deben registrarse?

## 5) Convenciones de test

- Ubicación: `src/test/java/` con el mismo paquete que el código (`com.example.bank.customer`).
- Mocking: no hay mocks en el test existente. Se usa la aplicación completa con MockMvc (CustomerApiTest.java:15-16).
- Cobertura: [TODO] no hay herramienta ni umbral configurado.

## 6) Evidencia

- pom.xml (versión de Java y dependencias)
- src/main/java/com/example/bank/customer/api/CustomerController.java:3-30
- src/main/java/com/example/bank/customer/service/CustomerService.java:10-31
- src/main/java/com/example/bank/customer/domain/Customer.java:12-17
- src/main/resources/application.properties:5
- src/test/java/com/example/bank/customer/CustomerApiTest.java:3-16
