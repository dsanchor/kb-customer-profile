# Relaciones técnicas del repositorio

## 1) Identidad y procedencia

| Campo | Valor |
|-------|-------|
| Versión del contrato | `2.0` |
| ID estable del documento | `github:dsanchor/kb-customer-profile:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-customer-profile` |
| URL | https://github.com/dsanchor/kb-customer-profile |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit de código analizado | `cd1c9c5be0a11761b4859a035a9bbd8d5bf53595` |
| Fecha de extracción | 2026-12-24 |
| Recuento de relaciones | 2 |

## 2) Relaciones respaldadas

### Relación 1

- Repositorio: `dsanchor/kb-customer-profile` · Commit analizado: `cd1c9c5be0a11761b4859a035a9bbd8d5bf53595`
- Origen: `Componente` · `github:dsanchor/kb-customer-profile:Componente:customer-profile` · Aplicación Spring Boot `customer-profile`
- Predicado: `expone`
- Destino: `Interfaz` · `github:dsanchor/kb-customer-profile:Interfaz:api-v1-customers` · API REST `/api/v1/customers`
- Protocolo y operaciones: HTTP. Los cuerpos de entrada se leen con `@RequestBody` (`CustomerController.java:36, 45`); el test usa `application/json` (`CustomerApiTest.java:22`). Operaciones: `POST /api/v1/customers`, `GET /api/v1/customers/{id}`, `PUT /api/v1/customers/{id}/compliance`
- Evidencia: `src/main/java/com/example/bank/customer/api/CustomerController.java` líneas 20-21, 35-36, 41-42, 44-45; origen en `src/main/java/com/example/bank/customer/CustomerApplication.java` líneas 6-8

### Relación 2

- Repositorio: `dsanchor/kb-customer-profile` · Commit analizado: `cd1c9c5be0a11761b4859a035a9bbd8d5bf53595`
- Origen: `Componente` · `github:dsanchor/kb-customer-profile:Componente:customer-profile` · Aplicación Spring Boot `customer-profile`
- Predicado: `usaAlmacen`
- Destino: `AlmacenDatos` · `github:dsanchor/kb-customer-profile:AlmacenDatos:h2-file-customer-profile` · Base H2 en fichero `jdbc:h2:file:./data/customer-profile`, tabla `customers`
- Dirección: lectura (`existsById`, `findById`) y escritura (`save`; modificación de la entidad gestionada en `updateCompliance`)
- Evidencia: `src/main/java/com/example/bank/customer/service/CustomerService.java` líneas 18-19, 24, 29-30; `src/main/java/com/example/bank/customer/repository/CustomerRepository.java` línea 6; `src/main/java/com/example/bank/customer/domain/Customer.java` líneas 12-13; `src/main/resources/application.properties` línea 3

