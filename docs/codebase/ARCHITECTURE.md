# Arquitectura

## 1) Estilo arquitectónico

- Estilo principal: en capas (api → service → repository → entidad JPA) dentro de un monolito Spring Boot.
- Justificación: los paquetes `api`, `service`, `repository` y `domain` existen por separado, y el controlador depende del servicio y no importa repositorios (`CustomerController.java:3-4`, `CustomerService.java:14`).
- Restricciones principales:
  - Sesión JPA cerrada tras la transacción (`spring.jpa.open-in-view=false`, `application.properties:5`).
  - Esquema generado por Hibernate (`spring.jpa.hibernate.ddl-auto=update`, `application.properties:4`), sin herramienta de migración en `pom.xml`.
  - Persistencia en fichero H2 local (`application.properties:3`).

## 2) Flujo del sistema

```text
HTTP (JSON) -> CustomerController -> CustomerService -> CustomerRepository (JPA) -> Customer / tabla customers -> respuesta JSON
```

Trazado de `POST /api/v1/customers`:

1. `CustomerController.create` recibe `CreateCustomer` con `@Valid` (`api/CustomerController.java:35-36`).
2. Llama a `CustomerService.create` (`CustomerController.java:37`).
3. El servicio, dentro de `@Transactional`, comprueba `existsById`. Si ya existe lanza 409 (`service/CustomerService.java:16-18`). Si no, hace `save` (línea 19).
4. `CustomerRepository` (`JpaRepository<Customer, String>`, `repository/CustomerRepository.java:6`) persiste la entidad `Customer` (`domain/Customer.java:12-13`).
5. El controlador devuelve `201 Created` con el `Location` y el cuerpo `Customer` (`CustomerController.java:38`).

`GET /api/v1/customers/{id}` sigue el mismo camino con `findById` y 404 si no existe (`CustomerService.java:22-24`). `PUT /api/v1/customers/{id}/compliance` carga la entidad y llama a `Customer.updateCompliance` (`CustomerService.java:27-31`, `Customer.java:52-56`).

## 3) Responsabilidades por capa

| Capa o módulo | Responsabilidad | No debe tener | Evidencia |
|---------------|-----------------|---------------|-----------|
| `api` | Mapeo HTTP, validación de entrada, códigos de respuesta | Reglas de existencia o acceso a repositorio | api/CustomerController.java |
| `service` | Reglas de existencia, 404/409 y límites transaccionales | Anotaciones de web (salvo `ResponseStatusException`) | service/CustomerService.java |
| `domain` | Estado de cliente y transición de compliance | Dependencias de Spring o de transporte | domain/Customer.java |
| `repository` | Acceso a datos con Spring Data | Lógica de negocio | repository/CustomerRepository.java |
| Bootstrap | Arranque de la aplicación | Lógica de negocio | CustomerApplication.java:6-8 |

## 4) Patrones reutilizados

| Patrón | Dónde | Por qué existe (según el código) |
|--------|-------|----------------------------------|
| Repository (Spring Data) | repository/CustomerRepository.java:6 | Acceso a datos sin implementación manual |
| Inyección por constructor | api/CustomerController.java:33; service/CustomerService.java:14 | Dependencias explícitas y `final` |
| DTO como `record` | api/CustomerController.java:23-30 | Entradas inmutables con validación declarativa |
| Bloqueo optimista | domain/Customer.java:37-38 (`@Version`) | Control de versiones en la entidad |
| Enum persistido como texto | domain/Customer.java:26-34 (`@Enumerated(STRING)`) | Estados legibles en la base de datos |
| Método de dominio para cambio de estado | domain/Customer.java:52-56 (`updateCompliance`) | Encapsula la mutación de estado |
| Transacción por servicio | service/CustomerService.java:16, 22, 27 | Límites de transacción en la capa de servicio |

## 5) Riesgos arquitectónicos conocidos

- Entidad JPA expuesta directamente en la API. Los endpoints devuelven `Customer` (CustomerController.java:36, 42, 45-46). Esto acopla el contrato HTTP al modelo de persistencia y expone `version` y `createdAt` (domain/Customer.java:35-38, 58-65).
- Comprobación y escritura no atómicas en `create`: `existsById` (línea 18) y `save` (línea 19) van en pasos separados. El comportamiento ante peticiones concurrentes con el mismo `id` no está probado. [TODO]
- No hay manejador global de errores (`@ControllerAdvice` o `@ExceptionHandler`) en `src/`. Los errores de dominio usan `ResponseStatusException` (CustomerService.java:18, 24).
- Sin seguridad configurada: no hay starter de seguridad en `pom.xml` (ver CONCERNS.md).

## 6) Evidencia

- src/main/java/com/example/bank/customer/CustomerApplication.java:6-8
- src/main/java/com/example/bank/customer/api/CustomerController.java:20-46
- src/main/java/com/example/bank/customer/service/CustomerService.java:10-31
- src/main/java/com/example/bank/customer/domain/Customer.java:12-65
- src/main/java/com/example/bank/customer/repository/CustomerRepository.java:6
- src/main/resources/application.properties:3-5
