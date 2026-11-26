# AI Workflow — Registro de Desarrollo con IA

Este documento registra el proceso de desarrollo del proyecto **Zelda: Ocarina of Time API** asistido por la IA **Junie** (JetBrains), incluyendo las decisiones tomadas, los fallos detectados y las correcciones aplicadas.

---

## 📋 Resumen del proyecto

API REST en Java con Servlets para gestionar regiones, mazmorras y objetos de Zelda: Ocarina of Time. Stack tecnológico: Jakarta Servlets 6.0, JDBC, Jackson 2.17, MySQL 8.0, Docker Compose, Tomcat 10.1, HTML5/CSS3/JS.

---

## 🔧 Iteraciones de desarrollo

### 1. Configuración inicial del repositorio

**Tarea**: Crear `.gitignore` (Java/Maven, Docker, `.env`) y `.env.example` con variables de entorno sin credenciales reales.

**Resultado**:
- `.gitignore`: Excluye `target/`, `*.class`, `*.jar`, `.idea/`, `.vscode/`, `/.docker/`, `.env`, y archivos del sistema.
- `.env.example`: Plantilla con `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `APP_PORT`.

---

### 2. Esquema de base de datos

**Tarea**: Crear `db/init.sql` con temática Zelda: tablas `regiones`, `mazmorras`, `objetos`, `mazmorra_objetos` con relaciones 1:N y N:M, más datos de prueba.

**Resultado**:
- 4 tablas con `ON DELETE RESTRICT`/`CASCADE` y `ON UPDATE CASCADE`.
- 6 regiones, 10 mazmorras, 15 objetos y ~50 asociaciones de prueba.

---

### 3. Configuración Maven y clases de modelo

**Tarea**: Configurar `pom.xml` para empaquetar WAR con Servlets, Jackson, MySQL Connector y JUnit 5. Crear clases de modelo y DTOs.

**Resultado**:
- `pom.xml`: WAR packaging, Java 17, Jakarta Servlet 6.0, Jackson 2.17, MySQL Connector 8.3, JUnit 5.
- Modelos: `Region`, `Mazmorra`, `Objeto`.
- DTOs: `RegionDTO` (con `totalMazmorras`), `MazmorraDTO` (enriquecido con `regionNombre` y `List<ObjetoDTO>`), `ObjetoDTO` (con `cantidad`), `MazmorraObjetosDTO` (tabla intermedia).

---

### 4. Capa DAO con JDBC

**Tarea**: Crear capa DAO con `PreparedStatement`, try-with-resources y excepciones personalizadas, leyendo conexión desde variables de entorno.

**Resultado**:
- `DatabaseException`: Excepción personalizada que envuelve `SQLException`.
- `DatabaseHelper`: Lee `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` de variables de entorno.
- DAOs: `RegionDAO`, `MazmorraDAO`, `ObjetoDAO`, `MazmorraObjetosDAO` con CRUD completo.
- **Seguridad**: `PreparedStatement` con parámetros `?` previene inyección SQL — los valores se envían por canales separados al servidor MySQL.

---

### 5. Capa Service y Control (Servlets)

**Tarea**: Crear capa Service con validaciones de negocio y capa Control con Servlets REST que devuelvan JSON con códigos HTTP adecuados.

**Resultado**:
- Services: `RegionService`, `MazmorraService`, `ObjetoService` con validaciones (nombre no vacío, duplicados, tipos válidos, existencia de referencias).
- Servlets: `RegionServlet` (`/api/regiones`), `MazmorraServlet` (`/api/mazmorras`), `ObjetoServlet` (`/api/objetos`).
- Códigos HTTP: `200`, `201`, `400`, `404`, `500`.

---

### 6. Interfaz web

**Tarea**: Crear interfaz HTML5/CSS3/JS con `fetch` para CRUD de mazmorras, regiones y objetos, sin Java ni SQL en las vistas.

**Resultado**:
- `index.html`: 3 pestañas (Regiones, Mazmorras, Objetos) con formularios y tablas.
- `css/style.css`: Estilos con temática Zelda (dorado/verde/marrón).
- `js/api.js`: Módulo central que abstrae `fetch` con `escapeHtml` (anti-XSS).
- `js/regiones.js`, `js/mazmorras.js`, `js/objetos.js`: CRUD completo con validaciones y mensajes de error claros.

---

### 7. Dockerización

**Tarea**: Crear `Dockerfile` multi-stage y `docker-compose.yml` con MySQL, Tomcat y Adminer.

**Resultado**:
- `Dockerfile`: Etapa 1 — `maven:3.9-eclipse-temurin-17` compila el WAR. Etapa 2 — `tomcat:10.1-jdk17` despliega `ROOT.war`.
- `docker-compose.yml`: 3 servicios — `db` (MySQL 8.0 con volumen persistente, `init.sql`, healthcheck), `app` (depends_on: service_healthy), `adminer`.

---

## 🐛 Fallos detectados y corregidos

### Fallo 1: Desalineación PostgreSQL/MySQL en `.env.example`

**Descripción**: Al revisar la consistencia entre `docker-compose.yml`, `.env.example` y `DatabaseHelper.java`, se detectó que `.env.example` usaba valores de PostgreSQL en lugar de MySQL:

| Variable | Valor incorrecto | Valor correcto |
|----------|-----------------|----------------|
| `DB_PORT` | `5432` (PostgreSQL) | `3306` (MySQL) |
| `DB_USER` | `postgres` | `root` (luego cambiado a `zelda`) |

**Causa**: Al crear `.env.example` inicialmente, se usaron los valores por defecto de PostgreSQL en lugar de MySQL, que es la base de datos del proyecto.

**Corrección**: Se actualizó `.env.example` con `DB_PORT=3306` y `DB_USER=root` (luego `zelda`). Se verificó que `docker-compose.yml` y `DatabaseHelper.java` ya usaban MySQL correctamente.

**Lección**: Al crear archivos de configuración, verificar siempre que los valores por defecto coinciden con la tecnología elegida en el proyecto.

---

### Fallo 2: `MYSQL_USER="root"` no permitido en MySQL Docker

**Descripción**: Al ejecutar `docker compose up --build -d`, el contenedor `zelda-db` marcó como "unhealthy" y `zelda-app` no pudo arrancar por la dependencia `service_healthy`. Los logs mostraban:

```
[ERROR] [Entrypoint]: MYSQL_USER="root", MYSQL_USER and MYSQL_PASSWORD are for configuring
a regular user and cannot be used for the root user
```

**Causa**: MySQL Docker no permite configurar el usuario `root` mediante `MYSQL_USER`/`MYSQL_PASSWORD`. El usuario root se configura con `MYSQL_ROOT_PASSWORD`. Como `DB_USER=root` en `.env`, la variable `MYSQL_USER: ${DB_USER}` en `docker-compose.yml` pasaba `"root"` a `MYSQL_USER`, lo cual es inválido.

**Corrección**: Se cambió `DB_USER` de `"root"` a `"zelda"` en todos los archivos afectados:
- `.env`: `DB_USER=zelda`
- `.env.example`: `DB_USER=zelda`
- `DatabaseHelper.java`: default `"zelda"` en lugar de `"root"`
- `db/init.sql`: Verificado que no tenía referencias a `root`.

**Lección**: Al usar imágenes oficiales de MySQL en Docker, el usuario `root` se gestiona con `MYSQL_ROOT_PASSWORD`. Para usuarios regulares, usar `MYSQL_USER`/`MYSQL_PASSWORD` con un nombre que no sea `"root"`.

---

### Fallo 3: `CharsetFilter` apuntando a la interfaz en lugar de una clase

**Descripción**: Tras corregir el fallo 2, la app se desplegó pero falló al iniciar. Los logs de Tomcat mostraron:

```
SEVERE [main] org.apache.catalina.core.StandardContext.filterStart
Exception starting filter [CharsetFilter]
java.lang.NoSuchMethodException: jakarta.servlet.Filter.<init>()
```

**Causa**: En `web.xml`, la configuración del filter apuntaba directamente a la interfaz:

```xml
<filter-class>jakarta.servlet.Filter</filter-class>
```

En lugar de a una clase que implementara la interfaz. Tomcat intentó instanciar la interfaz `jakarta.servlet.Filter`, que no tiene constructor sin argumentos.

**Corrección**:
1. Se creó `src/main/java/com/zelda/control/CharsetFilter.java` implementando `jakarta.servlet.Filter` con `init()`, `doFilter()` y `destroy()`.
2. Se corrigió `web.xml`:

```xml
<filter-class>com.zelda.control.CharsetFilter</filter-class>
```

3. Se reconstruyó la imagen Docker y se reiniciaron los contenedores. La app arrancó correctamente.

**Lección**: En `web.xml`, `<filter-class>` debe apuntar siempre a una clase concreta que implemente `jakarta.servlet.Filter`, nunca a la interfaz misma.

---

## ✅ Verificación final

| Paso | Estado | Evidencia |
|------|--------|-----------|
| 1. Crear `.env` con valores MySQL | ✓ | `DB_HOST=db`, `DB_PORT=3306`, `DB_USER=zelda`, `DB_PASSWORD=zelda1234` |
| 2. `docker compose down -v` y `up --build -d` | ✓ | 3 contenedores corriendo: zelda-db (healthy), zelda-app, zelda-adminer |
| 3. `docker compose ps` y `logs` | ✓ | Sin errores SEVERE, WAR desplegado en 1,405 ms |
| 4. Tests JUnit 5 (contenedor Maven) | ✓ | `BUILD SUCCESS` |
| 5. `README.md` generado | ✓ | Documentación completa del proyecto |
| 6. `AI_WORKFLOW.md` generado | ✓ | Registro de desarrollo con fallos y correcciones |

---

## 📊 Métricas del proyecto

| Componente | Cantidad |
|------------|----------|
| Clases Java | 21 (modelos, DTOs, DAOs, services, servlets, filter, util, exception) |
| Archivos JavaScript | 4 (api.js, regiones.js, mazmorras.js, objetos.js) |
| Endpoints REST | 15 (5 por recurso: GET lista, GET por ID, POST, PUT, DELETE) |
| Tablas SQL | 4 (regiones, mazmorras, objetos, mazmorra_objetos) |
| Datos de prueba | 6 regiones, 10 mazmorras, 15 objetos, ~50 asociaciones |
| Contenedores Docker | 3 (db, app, adminer) |
| Fallos detectados y corregidos | 3 (PostgreSQL/MySQL, MYSQL_USER root, CharsetFilter) |

---

## 🤖 Herramientas de IA utilizadas

- **Junie** (JetBrains) — Asistente de desarrollo con acceso al código base, terminal y búsqueda de archivos.
- Modelo LLM: `Qwen/Qwen3.6-27B-FP8`.
- Capacidades utilizadas: creación y edición de código, ejecución de terminal (Docker, Maven), búsqueda de patrones (grep/glob), análisis de logs.
