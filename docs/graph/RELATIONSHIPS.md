# Relaciones técnicas del repositorio

> **Estado: pendiente de revisión humana.** Este documento no está aprobado. No es una importación de grafo ni prueba que la extracción o la resolución de entidades haya funcionado.

## 1) Identidad y procedencia

| Campo | Valor |
|-------|-------|
| Versión del contrato | `1.0` |
| ID estable del documento (provisional) | `github:dsanchor/kb-customer-profile:docs/graph/RELATIONSHIPS.md` |
| Tipo de fuente | `github` |
| Propietario / repositorio | `dsanchor` / `kb-customer-profile` (contexto del workflow) |
| URL | https://github.com/dsanchor/kb-customer-profile |
| Documento fuente | `docs/graph/RELATIONSHIPS.md` |
| Commit de código analizado | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` (`git rev-parse HEAD`) |
| Skill `acquire-codebase-knowledge` (SHA) | `0205208ddd355a41ddf4936838748f74047f08fa` |
| Skill `map-repository-relationships` (SHA) | `006318fa22ded6e9c3336798c18ad1399cc4c3f7` |
| Fecha de extracción | 2026-12-24 (fecha del análisis) |
| Rama de publicación | Desconocida en el momento del análisis |
| Commit de documentación | Desconocido en el momento del análisis; se creará al proponer la PR |
| Revisión | Pendiente. No hay aprobación humana |
| Documento a reemplazar | Ninguno. En el commit analizado no existía `docs/graph/RELATIONSHIPS.md` |

## 2) Entidades

Los identificadores marcados como provisionales no son canónicos. No se asume una identidad global.

### 2.1 Componentes

| Identificador | Nombre | Tipo técnico | Evidencia |
|---------------|--------|--------------|-----------|
| `customer-profile` (provisional) | Aplicación Spring Boot `customer-profile` | Aplicación ejecutable Spring Boot 3.4.3 sobre Java 17 | pom.xml:4, 13; src/main/java/com/example/bank/customer/CustomerApplication.java:6-10; src/main/resources/application.properties:1-2 |
| `publish-codebase-docs` (provisional) | Workflow de publicación, job `publish` | Workflow de GitHub Actions, disparado por push a `main` con filtro de rutas | .github/workflows/publish-codebase-docs.yml:1, 3-10, 20-22 |
| `generate-codebase-knowledge` (provisional) | Workflow agéntico de generación de documentación | Workflow gh-aw con `engine: copilot`. Clasificación como Componente pendiente (ver 5.1, pregunta 6) | .github/workflows/generate-codebase-knowledge.md:2-5; .github/workflows/generate-codebase-knowledge.lock.yml:52 |

### 2.2 Interfaces

| Identificador | Nombre | Tipo técnico | Evidencia |
|---------------|--------|--------------|-----------|
| `customer-profile.rest.api-v1-customers` (provisional) | API REST `/api/v1/customers` | HTTP/JSON. Operaciones: `POST /api/v1/customers`, `GET /api/v1/customers/{id}`, `PUT /api/v1/customers/{id}/compliance` | src/main/java/com/example/bank/customer/api/CustomerController.java:20-21, 35-36, 41-42, 44-45 |
| `azure-storage-blob-cli` (provisional) | Operaciones `az storage blob` (existencia, subida y borrado) | Interfaz de línea de comandos. El proveedor del endpoint no se resuelve desde el repositorio: la cuenta procede de variables externas | .github/workflows/publish-codebase-docs.yml:81-89, 91-98, 100-106, 132-134, 136-142 |
| `azure-login-action-v2` (provisional) | Acción `azure/login@v2` (inicio de sesión OIDC) | Acción de GitHub externa. Su contrato no está en el repositorio | .github/workflows/publish-codebase-docs.yml:14, 44-48 |

### 2.3 Almacenes de datos

| Identificador | Nombre | Tipo técnico | Evidencia |
|---------------|--------|--------------|-----------|
| `h2-file-customer-profile` (provisional) | Base H2 en fichero `./data/customer-profile`, tabla `customers` | H2 embebido; esquema gestionado con `ddl-auto=update`. La ruta es relativa al directorio de ejecución | src/main/resources/application.properties:3-4; src/main/java/com/example/bank/customer/domain/Customer.java:12-13 |
| `azure-blob-container:github-knowledge` (provisional) | Contenedor `github-knowledge` | Azure Blob Storage. La cuenta se define en la variable `BRAIN_STORAGE_ACCOUNT_NAME`, cuyo valor no está en el repositorio | .github/workflows/publish-codebase-docs.yml:29-33, 52, 58 |
| `azure-blob-container:graph-knowledge` (provisional) | Contenedor `graph-knowledge` | Azure Blob Storage. La cuenta se define en la variable `BRAIN_GRAPH_STORAGE_ACCOUNT_NAME`, cuyo valor no está en el repositorio | .github/workflows/publish-codebase-docs.yml:29-33, 113, 121 |

### 2.4 Sistemas y eventos

No hay `Sistema` ni `Evento` con evidencia suficiente para declararlos como entidades. Ver sección 4 (P1 y P2).

## 3) Relaciones respaldadas

Todas las relaciones de esta sección tienen evidencia directa en el commit `6e30bbc4c57c8da0f92e250d75505dc2b3689934`. Lectura y escritura se registran solo cuando el código lo soporta.

| # | Origen (tipo · id · nombre) | Predicado | Destino (tipo · id · nombre) | Dirección | Evidencia (ruta:líneas) | Commit analizado |
|---|-----------------------------|-----------|------------------------------|-----------|-------------------------|------------------|
| R1 | Componente · `customer-profile` · Aplicación Spring Boot `customer-profile` | `expone` | Interfaz · `customer-profile.rest.api-v1-customers` · API REST `/api/v1/customers` | — | src/main/java/com/example/bank/customer/api/CustomerController.java:20-21, 35-36, 41-42, 44-45 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |
| R2 | Componente · `customer-profile` · Aplicación Spring Boot `customer-profile` | `usaAlmacen` | AlmacenDatos · `h2-file-customer-profile` · Base H2 en fichero, tabla `customers` | Lectura: `existsById`, `findById`. Escritura: `save`, y mutación por `updateCompliance` | src/main/java/com/example/bank/customer/service/CustomerService.java:18-19, 24, 29-30; src/main/java/com/example/bank/customer/repository/CustomerRepository.java:6; src/main/resources/application.properties:3 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |
| R3 | Componente · `publish-codebase-docs` · Workflow de publicación (job `publish`) | `usaAlmacen` | AlmacenDatos · `azure-blob-container:github-knowledge` · Contenedor `github-knowledge` | Escritura: `upload`, `delete`. Lectura: `exists` | .github/workflows/publish-codebase-docs.yml:52, 58, 81-89, 91-98, 100-106 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |
| R4 | Componente · `publish-codebase-docs` · Workflow de publicación (job `publish`) | `usaAlmacen` | AlmacenDatos · `azure-blob-container:graph-knowledge` · Contenedor `graph-knowledge` | Escritura: `upload`, `delete`. Lectura: `exists` | .github/workflows/publish-codebase-docs.yml:113, 121, 132-134, 136-142 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |
| R5 | Componente · `publish-codebase-docs` · Workflow de publicación (job `publish`) | `invoca` | Interfaz · `azure-storage-blob-cli` · Operaciones `az storage blob` | — | .github/workflows/publish-codebase-docs.yml:81-89, 91-98, 100-106, 132-134, 136-142 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |
| R6 | Componente · `publish-codebase-docs` · Workflow de publicación (job `publish`) | `invoca` | Interfaz · `azure-login-action-v2` · Acción `azure/login@v2` | — | .github/workflows/publish-codebase-docs.yml:44-48 | `6e30bbc4c57c8da0f92e250d75505dc2b3689934` |


Notas sobre las relaciones:

- R2: la lectura y escritura son inferidas del código de servicio, no de una prueba de ejecución. Ver sección 5, limitaciones.
- R3 y R4: el nombre del contenedor es literal en el repositorio. La cuenta de almacenamiento no está resuelta (ver 5.1, pregunta 2).
- No hay relaciones `llamaA`, `publica` ni `consume` respaldadas por evidencia.

## 4) Pendientes de revisión

Estos elementos son candidatos. No se expresan como tripletas ni se incluyen en la sección 3.

- **P1. Pertenencia a un Sistema (`perteneceA`).** El `artifactId` (pom.xml:4) y `spring.application.name` (application.properties:1) dan un nombre al componente, pero no hay evidencia de un agrupador ni de membresía explícita. Ver 5.1, pregunta 1.
- **P2. Evento candidato de disparo.** El workflow de publicación se ejecuta con `push` a `main` cuando cambian `docs/codebase/**` o `docs/graph/**` (publish-codebase-docs.yml:3-10). Es un disparador de GitHub, no un mensaje entre componentes del repositorio, y el productor no está identificado. No se asserta `consume`.
- **P3. Relación entre generación y publicación.** `generate-codebase-knowledge` no llama a `publish-codebase-docs` ni emite un evento directo. Su salida es una PR (generate-codebase-knowledge.md:36-51, `create-pull-request`). Cualquier vínculo depende de un merge externo y no se puede respaldar desde el repositorio.
- **P4. Invocación del motor Copilot.** El workflow declara `engine: copilot` (generate-codebase-knowledge.md:5) y `copilot-requests: write` (línea 9). La ejecución la gestiona el runtime de gh-aw, y su contrato no está en el repositorio.
- **P5. Skills externos.** El workflow fija dos skills por SHA (generate-codebase-knowledge.md:12-14). Son instrucciones, no Interfaz ni Componente, y no se modelan. Además, `.github/skills/` aparece como no versionado en este clon (`git status`: `?? .github/skills/`), así que la copia local no se puede verificar desde el historial.
- **P6. Repositorio Git como almacén.** El workflow de generación escribe `docs/codebase/` y `docs/graph/` vía PR. Que el repositorio sea un AlmacenDatos no está definido, así que no se asserta `usaAlmacen`.

## 5) Cuestiones sin resolver y limitaciones

### 5.1 Preguntas pendientes

1. [ASK USER] ¿Qué Sistema lógico agrupa `customer-profile` y, si aplica, los workflows de generación y publicación? (P1)
2. [ASK USER] ¿Cuáles son las cuentas de almacenamiento de `github-knowledge` y `graph-knowledge`? Sus nombres proceden de variables del repositorio (publish-codebase-docs.yml:29-33) cuyos valores no están en el repositorio.
3. [ASK USER] ¿Qué proveedor y endpoint corresponden a `azure/login@v2` y a `az storage blob`? Solo se conoce el nombre de la interfaz.
4. [ASK USER] ¿El push a `main` que dispara la publicación procede del merge de la PR de generación u otro flujo? ¿Debe modelarse como Evento? (P2, P3)
5. [ASK USER] ¿Debe modelarse el repositorio Git como AlmacenDatos del workflow de generación? (P6)
6. [ASK USER] ¿Los dos workflows son Componentes en el sentido del vocabulario (unidad ejecutable o batch job), o deben excluirse?
7. [ASK USER] ¿Es intencionado el nombre de blob? Los documentos usan `REPOSITORY/<fichero>` (publish-codebase-docs.yml:71), mientras el grafo usa `github/REPOSITORY/RELATIONSHIPS.md` (línea 120).
8. [ASK USER] ¿Debe modelarse el H2 en memoria de los tests (`jdbc:h2:mem:customers-test`, src/test/java/com/example/bank/customer/CustomerApiTest.java:15) como AlmacenDatos? Se ha excluido por ser de test.
9. [ASK USER] ¿Qué directorio de trabajo usa el despliegue? La ruta relativa `./data/customer-profile` determina la identidad de `h2-file-customer-profile`.

### 5.2 Limitaciones del análisis

- **Vocabulario.** Las clases internas (`api`, `service`, `repository`, `domain`) no son Componentes. Sus llamadas internas (`CustomerController` → `CustomerService` → `CustomerRepository`) no son `llamaA`.
- **Búsquedas negativas.** Búsqueda por patrones en `src/` y `pom.xml` sin coincidencias para clientes HTTP salientes (`RestTemplate`, `WebClient`, `HttpClient`, `RestClient`, Feign), mensajería (Kafka, JMS, RabbitMQ), `@Scheduled`, `@Async`, `@EventListener`, `@Value`, `getenv` y `${`. Esta ausencia se refiere solo al commit analizado.
- **Sin ejecución.** No se han compilado ni ejecutado el código ni los tests. Las relaciones son estáticas.
- **Clon superficial.** `git rev-parse --is-shallow-repository` devuelve `true`. No se usa historial de Git como evidencia de relaciones.
- **Sin despliegue.** No hay Dockerfile, compose ni manifiestos de despliegue. El lugar de ejecución del Componente es desconocido.
- **Sin documentación de intención.** No hay README, PRD, TRD, ROADMAP, SPEC ni DESIGN en el repositorio.

## 6) Actualización y retirada

- Este es el primer documento de relaciones de `docs/graph/` en el repositorio.
- Si cambian componentes o relaciones, este documento debe reemplazarse manteniendo el mismo ID estable.
- Retirar una entidad o relación del grafo requiere un proceso externo de reconciliación. Este documento no provoca borrados automáticos.
- La extracción se publica como propuesta para revisión humana, no como resultado aprobado.
