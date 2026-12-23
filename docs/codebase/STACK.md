# Stack tecnológico

Análisis sobre el commit de código `07419ea3932d378f9e98528f72b3e2d3161ae720` (rama `main`).

## 1) Resumen de runtime

| Área | Valor | Evidencia |
|------|-------|-----------|
| Lenguaje principal | Java, `java.version` = 17 | pom.xml:5 |
| Runtime + versión | JVM 17 (declarado; no ejecutado en este análisis) | pom.xml:5 |
| Framework base | Spring Boot 3.4.3 mediante `spring-boot-starter-parent` | pom.xml:3 |
| Gestor de paquetes | Maven. No hay wrapper `mvnw` ni `.mvn/` | pom.xml; listado de `git ls-files` |
| Sistema de build | Maven + `spring-boot-maven-plugin` | pom.xml:13 |
| Identidad del artefacto | `com.example.bank:customer-profile:1.0.0-SNAPSHOT` | pom.xml:4 |

## 2) Dependencias de producción

Las versiones concretas las gestiona el parent de Spring Boot 3.4.3 (no hay versiones explícitas en `pom.xml`). [TODO] Confirmar versiones resueltas con `mvn dependency:tree`.

| Dependencia | Versión | Rol en el sistema | Evidencia |
|-------------|---------|-------------------|-----------|
| `spring-boot-starter-web` | gestionada (Boot 3.4.3) | API REST sobre Spring MVC | pom.xml:7 |
| `spring-boot-starter-data-jpa` | gestionada (Boot 3.4.3) | Persistencia JPA/Hibernate y `JpaRepository` | pom.xml:8 |
| `spring-boot-starter-validation` | gestionada (Boot 3.4.3) | Bean Validation (`@Valid`, `@NotBlank`, `@Pattern`, `@Size`) | pom.xml:9 |
| `com.h2database:h2` | gestionada, scope `runtime` | Base de datos embebida en fichero | pom.xml:10 |

No hay dependencias de seguridad, observabilidad (actuator/micrometer), mensajería ni cliente HTTP saliente en `pom.xml`.

## 3) Toolchain de desarrollo

| Herramienta | Propósito | Evidencia |
|-------------|-----------|-----------|
| `spring-boot-starter-test` (scope `test`) | JUnit 5, Spring Test, MockMvc | pom.xml:11; src/test/java/com/example/bank/customer/CustomerApiTest.java:8-13 |
| `spring-boot-maven-plugin` | Build y ejecución (`spring-boot:run`) | pom.xml:13 |
| Lint / formato | No configurado (no hay `.editorconfig`, checkstyle, spotless ni similares en el repo) | Salida del scan, sección LINTING; `git ls-files` |
| Cobertura | No configurada (no hay JaCoCo en `pom.xml`) | pom.xml |
| Contenedores | No hay Dockerfile ni compose | Salida del scan, sección CONTAINERS |

## 4) Comandos clave

Comandos estándar de Maven. **No ejecutados en este análisis**: el intento de verificar `java` y `mvn` fue denegado por permisos.

```bash
# [TODO] verificar: instalar dependencias y compilar
mvn -B package

# [TODO] verificar: ejecutar tests
mvn -B test

# [TODO] verificar: arrancar la aplicación (puerto 8101)
mvn spring-boot:run
```

## 5) Configuración y entorno

- Fuentes de configuración: `src/main/resources/application.properties:1-5`.
- Propiedades relevantes:
  - `server.port=8101` (línea 2).
  - `spring.datasource.url=jdbc:h2:file:./data/customer-profile` (línea 3). Ruta relativa al directorio de ejecución.
  - `spring.jpa.hibernate.ddl-auto=update` (línea 4).
  - `spring.jpa.open-in-view=false` (línea 5).
- Variables de entorno requeridas: ninguna leída explícitamente. No hay placeholders `${...}` ni llamadas a `getenv` en `src/`. [TODO] confirmar en ejecución.
- Credenciales de datasource: no aparecen en el repositorio. Se usan los valores por defecto de Spring Boot. [TODO] confirmar.
- Restricciones de runtime: la base de datos es un fichero local en `./data/`. No hay Dockerfile ni configuración de despliegue en el repositorio.

## 6) Evidencia

- pom.xml (líneas 3-13)
- src/main/resources/application.properties (líneas 1-5)
- .gitattributes (marca `.github/workflows/*.lock.yml` como generado)
- Salida del scan (secciones STACK DETECTION, CONTAINERS, LINTING)
