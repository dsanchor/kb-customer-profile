# Relaciones técnicas de customer-profile

Contract: 3.0
Document ID: github:dsanchor/kb-customer-profile:docs/graph/RELATIONSHIPS.md
Source: github, dsanchor/kb-customer-profile
Repository: https://github.com/dsanchor/kb-customer-profile
Source document: docs/graph/RELATIONSHIPS.md
Analyzed commit: f69ea215bb8a6c4149ee4449bc547bf6aa120230
Extraction date: 2026-12-24
Relationship count: 2

## Componente de ejecución customer-profile

La aplicación Spring Boot `customer-profile` (`github:dsanchor/kb-customer-profile:component:customer-profile`) es una unidad ejecutable. Usa Spring Boot 3.4.3 sobre Java 17, se empaqueta con `spring-boot-maven-plugin`, se identifica como `customer-profile` (`spring.application.name`) y configura el puerto 8101 (`server.port`).

Evidencia: `pom.xml` (líneas 3, 5, 13); `src/main/java/com/example/bank/customer/CustomerApplication.java` (líneas 6-10, clase con `@SpringBootApplication` y método `main`); `src/main/resources/application.properties` (líneas 1-2).

## Interfaz REST de clientes expuesta por customer-profile

El componente `customer-profile` expone la interfaz `github:dsanchor/kb-customer-profile:interface:rest-api-v1-customers`, una API HTTP con cuerpos JSON bajo `/api/v1/customers`. Incluye tres operaciones:

- `POST /api/v1/customers` (método `create`): crea un cliente a partir de un cuerpo validado con `@Valid`.
- `GET /api/v1/customers/{id}` (método `get`): devuelve un cliente por identificador.
- `PUT /api/v1/customers/{id}/compliance` (método `updateCompliance`): actualiza el estado, el estado KYC y el nivel de riesgo de un cliente.

Evidencia: `src/main/java/com/example/bank/customer/api/CustomerController.java`, clase `CustomerController` con `@RestController` y `@RequestMapping("/api/v1/customers")` (líneas 20-21); `create` (líneas 35-39); `get` (líneas 41-42); `updateCompliance` (líneas 44-47). Los cuerpos de petición se deserializan con `@RequestBody` (líneas 36 y 45), y el test usa `application/json` (`src/test/java/com/example/bank/customer/CustomerApiTest.java`, línea 22).

## Almacén H2 de clientes usado por customer-profile

El componente `customer-profile` usa el almacén `github:dsanchor/kb-customer-profile:data-store:h2-file-customer-profile`, una base de datos H2 en fichero configurada con `jdbc:h2:file:./data/customer-profile`. La ruta es relativa al directorio desde el que se arranca la aplicación. Hibernate gestiona el esquema con `spring.jpa.hibernate.ddl-auto=update`, y la entidad `Customer` se mapea a la tabla `customers`.

Lectura: `CustomerService.create` comprueba la existencia con `existsById` (línea 18); `CustomerService.get` lee con `findById` (línea 24); `CustomerService.updateCompliance` carga el cliente mediante `get` (línea 29).

Escritura: `CustomerService.create` guarda el nuevo cliente con `save` (línea 19). `CustomerService.updateCompliance`, anotado con `@Transactional`, modifica el estado de la entidad gestionada mediante `Customer.updateCompliance` (`domain/Customer.java`, líneas 52-56).

Evidencia: `src/main/resources/application.properties` (líneas 3-4); `src/main/java/com/example/bank/customer/domain/Customer.java` (líneas 12-13, `@Table(name = "customers")`); `src/main/java/com/example/bank/customer/repository/CustomerRepository.java` (línea 6); `src/main/java/com/example/bank/customer/service/CustomerService.java` (líneas 16-31).
