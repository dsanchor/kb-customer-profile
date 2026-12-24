# Estructura del código

## 1) Mapa de nivel superior

| Ruta | Propósito | Evidencia |
|------|-----------|-----------|
| `pom.xml` | Descriptor Maven: parent Spring Boot, dependencias y plugin | pom.xml |
| `src/main/java/com/example/bank/customer/` | Código de la aplicación | Listado de `git ls-files` |
| `src/main/resources/` | `application.properties` | src/main/resources/application.properties |
| `src/test/java/com/example/bank/customer/` | Test de integración de la API | src/test/java/com/example/bank/customer/CustomerApiTest.java |
| `.github/workflows/` | Workflows de generación (`generate-codebase-knowledge.md` fuente y `.lock.yml` generado) y de publicación (`publish-codebase-docs.yml`) | .github/workflows/generate-codebase-knowledge.md; .github/workflows/publish-codebase-docs.yml |
| `.github/skills/acquire-codebase-knowledge/` | Skill usado por el workflow. No forma parte de la aplicación. Sin versionar en este clon (`git status` muestra `?? .github/skills/`) | Ruta del skill; SKILL.md |
| `.github/skills/map-repository-relationships/` | Skill usado para `docs/graph/`. Sin versionar en este clon | SKILL.md |
| `docs/graph/` | Documento de relaciones entre componentes (`RELATIONSHIPS.md`) | docs/graph/RELATIONSHIPS.md |
| `.github/aw/actions-lock.json` | Lock de acciones del workflow | `git ls-files` |
| `docs/codebase/` | Documentación generada (estos siete ficheros) | Este directorio |
| `.gitattributes` | Marca `*.lock.yml` como `linguist-generated` | .gitattributes |

## 2) Puntos de entrada

- Entrada principal: `src/main/java/com/example/bank/customer/CustomerApplication.java:6-8`. Contiene `@SpringBootApplication` y el método `main`.
- Entradas secundarias (worker, CLI, jobs): ninguna encontrada.
- Selección de la entrada: no hay `mainClass` explícito en `pom.xml:13`. Se usa la detección por defecto del `spring-boot-maven-plugin`. [TODO] confirmar con `mvn package` y revisión del manifiesto del JAR.

## 3) Límites de módulos

Un único módulo Maven. Las capas están organizadas por paquete bajo `com.example.bank.customer`.

| Límite | Qué contiene | Qué no debe contener (según el código actual) |
|--------|--------------|-----------------------------------------------|
| `api` (`CustomerController.java`) | Endpoints REST, DTOs de entrada como `record` | Acceso directo a repositorios. Ningún import de `repository`; el controlador importa `Customer` (línea 3) y `CustomerService` (línea 4) |
| `service` (`CustomerService.java`) | Reglas de existencia (409/404) y transacciones | Anotaciones de capa web como `@RestController` o `@RequestMapping`. Lanza `ResponseStatusException` con `HttpStatus` (`CustomerService.java:5, 8, 18, 24`) |
| `domain` (`Customer.java`) | Entidad JPA y enums de estado, KYC y riesgo | Lógica de transporte o de repositorio |
| `repository` (`CustomerRepository.java`) | Interfaz `JpaRepository<Customer, String>` | Lógica de negocio |

## 4) Reglas de nombrado y organización

- Patrón de ficheros: `PascalCase.java`, un tipo público por fichero con el mismo nombre. Ejemplo: `api/CustomerController.java`.
- Organización de directorios: por capa técnica (`api`, `service`, `domain`, `repository`), no por funcionalidad.
- Paquetes: minúsculas.
- Alias de imports o rutas: ninguno. No hay `paths` ni alias configurados.

## 5) Evidencia

- pom.xml
- src/main/java/com/example/bank/customer/CustomerApplication.java:6-8
- src/main/java/com/example/bank/customer/api/CustomerController.java:4, 20-22
- src/main/java/com/example/bank/customer/service/CustomerService.java:10-11
- src/main/java/com/example/bank/customer/domain/Customer.java:12-13
- src/main/java/com/example/bank/customer/repository/CustomerRepository.java:6
- src/main/resources/application.properties
- src/test/java/com/example/bank/customer/CustomerApiTest.java:15-17
