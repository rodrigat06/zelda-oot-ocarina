[README.md](https://github.com/user-attachments/files/35451263/README.md)
# Zelda: Ocarina of Time — API REST

API REST y minijuego interactivo desarrollados en Java para explorar Hyrule y aprender melodías de **The Legend of Zelda: Ocarina of Time**.

## 🏛️ Arquitectura

| Capa | Tecnología | Descripción |
|------|-----------|-------------|
| **Control** | Jakarta Servlets 6.0 | API REST CRUD y rutas de juego (`/api/ocarina`) con JSON |
| **Service** | Java puro | Validaciones de negocio y puntuaciones |
| **DAO** | JDBC + PreparedStatement | Acceso a datos con try-with-resources |
| **Modelo** | Java POJOs | Regiones, mazmorras, objetos, canciones y puntuaciones |
| **DTOs** | Jackson 2.17 | Respuestas enriquecidas de API y del minijuego |
| **Base de datos** | MySQL 8.0 | 6 tablas para el CRUD, las canciones y las puntuaciones |
| **Frontend** | HTML5 + CSS3 + JS (fetch, Web Audio API) | Minijuego de la Ocarina y gestión CRUD |
| **Contenedores** | Docker + Docker Compose | Tomcat 10.1, MySQL 8.0, Adminer |

## 📊 Modelo de datos

```
regiones (1) ──── (N) mazmorras
mazmorras (N) ──── (N) objetos  ←  mazmorra_objetos (tabla intermedia)
ocarina_canciones (1) ──── (N) ocarina_puntuaciones
```

- **`regiones` → `mazmorras` (1:N)**: Una región tiene muchas mazmorras. `ON DELETE RESTRICT` protege las regiones con mazmorras.
- **`mazmorras` ↔ `objetos` (N:M)**: Relación muchos-a-muchos vía `mazmorra_objetos`. `ON DELETE CASCADE` limpia las asociaciones al borrar una mazmorra.

## 🚀 Instalación con Docker

### 1. Configurar variables de entorno

```bash
cp .env.example .env
```

Edita `.env` con tus valores:

```
DB_HOST=db
DB_PORT=3306
DB_NAME=zelda_oot
DB_USER=zelda
DB_PASSWORD=tu_contraseña_segura
APP_PORT=8080
```

### 2. Levantar los servicios

```bash
docker compose up --build -d
```

Esto construye la imagen Java WAR, levanta MySQL (ejecutando `db/init.sql`), inicia Tomcat con la app y Adminer.

### 3. Acceder a los servicios

| Servicio | URL | Descripción |
|----------|-----|-------------|
| **API + Frontend** | `http://localhost:8080` | Interfaz web y endpoints REST |
| **Adminer** | `http://localhost:8081` | Gestión visual de la base de datos |
| **MySQL** | `localhost:3306` | Base de datos (usuario: `zelda`) |

### 4. Detener los servicios

```bash
docker compose down
```

Para eliminar también los datos persistentes:

```bash
docker compose down -v
```

## 🔌 Endpoints de la API

### Ocarina

| Método | URL | Descripción |
|--------|-----|-------------|
| `GET` | `/api/ocarina/canciones` | Lista las melodías disponibles y sus secuencias de notas |
| `GET` | `/api/ocarina/puntuaciones` | Consulta el top 10 de puntuaciones guardadas |
| `POST` | `/api/ocarina/puntuaciones` | Guarda una puntuación (`jugador`, `cancionId`, `puntuacion`) |

El minijuego incluye práctica para descubrir las seis melodías de Ocarina of Time y retos de memoria
con puntuación de hasta 100 puntos; el catálogo y el marcador se almacenan en MySQL.
Las notas usan D4, F4, A4, B4 y D5 con sonido de ocarina generado por Web Audio API;
su timbre incluye aire sutil y vibrato progresivo, y puedes sostener cada nota manteniendo
pulsado un botón o una tecla. Al completar una partitura se reproduce automáticamente
la melodía con su propio ritmo; los controles responden a las flechas y a la tecla `A`.

### Regiones

| Método | URL | Descripción |
|--------|-----|-------------|
| `GET` | `/api/regiones` | Listar todas las regiones |
| `GET` | `/api/regiones?id={id}` | Obtener una región por ID |
| `POST` | `/api/regiones` | Crear una región (body JSON) |
| `PUT` | `/api/regiones?id={id}` | Actualizar una región (body JSON) |
| `DELETE` | `/api/regiones?id={id}` | Eliminar una región |

### Mazmorras

| Método | URL | Descripción |
|--------|-----|-------------|
| `GET` | `/api/mazmorras` | Listar todas las mazmorras |
| `GET` | `/api/mazmorras?id={id}` | Obtener una mazmorra por ID |
| `GET` | `/api/mazmorras?regionId={id}` | Filtrar mazmorras por región |
| `POST` | `/api/mazmorras` | Crear una mazmorra (body JSON) |
| `PUT` | `/api/mazmorras?id={id}` | Actualizar una mazmorra (body JSON) |
| `DELETE` | `/api/mazmorras?id={id}` | Eliminar una mazmorra |

### Objetos

| Método | URL | Descripción |
|--------|-----|-------------|
| `GET` | `/api/objetos` | Listar todos los objetos |
| `GET` | `/api/objetos?id={id}` | Obtener un objeto por ID |
| `GET` | `/api/objetos?tipo={tipo}` | Filtrar objetos por tipo (item, corazón, llave, medicina) |
| `POST` | `/api/objetos` | Crear un objeto (body JSON) |
| `PUT` | `/api/objetos?id={id}` | Actualizar un objeto (body JSON) |
| `DELETE` | `/api/objetos?id={id}` | Eliminar un objeto |

### Códigos HTTP

| Código | Significado |
|--------|-------------|
| `200 OK` | Petición exitosa (GET, PUT, DELETE) |
| `201 Created` | Recurso creado exitosamente (POST) |
| `400 Bad Request` | Validación fallida (nombre vacío, duplicado, tipo inválido) |
| `404 Not Found` | Recurso no encontrado |
| `500 Internal Server Error` | Error del servidor |

## 📁 Estructura del proyecto

```
zelda-oot/
├── Dockerfile                  # Multi-stage: Maven → Tomcat
├── docker-compose.yml          # Servicios: db, app, adminer
├── pom.xml                     # Maven: Servlets, Jackson, MySQL, JUnit 5
├── .env.example                # Plantilla de variables de entorno
├── .gitignore                  # Exclusiones Java/Maven/Docker/.env
├── db/
│   └── init.sql                # Esquema MySQL + datos de prueba Zelda
├── src/
│   ├── main/
│   │   ├── java/com/zelda/
│   │   │   ├── control/        # Servlets REST, ocarina + CharsetFilter
│   │   │   ├── service/        # Validaciones de negocio
│   │   │   ├── dao/            # CRUD con JDBC + PreparedStatement
│   │   │   ├── model/          # POJOs de CRUD, canciones y puntuaciones
│   │   │   ├── dto/            # DTOs de API y ocarina
│   │   │   ├── util/           # DatabaseHelper (conexión MySQL)
│   │   │   └── exception/      # DatabaseException personalizada
│   │   └── webapp/
│   │       ├── index.html      # Minijuego y CRUD en 4 pestañas
│   │       ├── css/style.css   # Estilos temática Zelda
│   │       ├── js/             # CRUD con fetch API
│   │       │   ├── api.js      # Cliente REST centralizado
│   │       │   ├── ocarina.js  # Melodías, reto y Web Audio API
│   │       │   ├── regiones.js
│   │       │   ├── mazmorras.js
│   │       │   └── objetos.js
│   │       └── WEB-INF/web.xml # Configuración de sesión y filtros
│   └── test/java/com/zelda/    # Tests JUnit 5
└── README.md
```

## 🔒 Seguridad

- **Inyección SQL**: Prevención total mediante `PreparedStatement` con parámetros `?`. Los valores se envían por canales separados al servidor MySQL y nunca se interpretan como código SQL.
- **Credenciales**: Las contraseñas se leen desde variables de entorno (`.env`), nunca hardcodeadas. El archivo `.env` está excluido en `.gitignore`.
- **XSS**: La interfaz web usa `escapeHtml()` para sanitizar el contenido antes de renderizarlo en el DOM.

## 🧪 Tests

Para ejecutar los tests de JUnit 5 sin Maven en el PATH:

```bash
docker run --rm -v "${PWD}:/app" -w /app maven:3.9-eclipse-temurin-17 mvn test
```

## 📝 Licencia

Proyecto educativo — The Legend of Zelda © Nintendo.
