
# Swag Vynil - Backend

API REST para la gestión de la tienda de vinilos Swag Vynil. Permite administrar usuarios, autenticación, productos, categorías y boletas.

## Tecnologías

- Java 21
- Spring Boot 4.2.0
- Spring Data JPA
- Spring Security
- JWT 0.13.0
- MySQL
- Swagger / OpenAPI
- Maven
- JUnit
- JaCoCo
- H2 para pruebas

## Requisitos

- JDK 21
- MySQL Server
- Git (opcional)

El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven globalmente.

## Instalación

Clonar el repositorio:

```bash
git clone https://github.com/Fakiier/swag-vynil-backend.git
cd swag-vynil-backend
```

## Configuración de la base de datos

Crear la base de datos en MySQL:

```sql
CREATE DATABASE swag_vynil
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

Configuración predeterminada:

| Parámetro | Valor |
|---|---|
| Motor | MySQL |
| Base de datos | swag_vynil |
| Host | localhost |
| Puerto MySQL | 3306 |
| Usuario | root |
| Puerto API | 8080 |

Si las credenciales o el puerto de MySQL son diferentes, deben ajustarse en `src/main/resources/application.properties`.

## Variables de entorno

La aplicación requiere la variable `JWT_SECRET` para firmar los tokens. Debe contener una clave segura de al menos 32 caracteres.

En PowerShell:

```powershell
$env:JWT_SECRET="reemplazar-por-una-clave-segura-de-al-menos-32-caracteres"
```

No se debe publicar esta clave ni incorporarla al repositorio.

## Ejecución

Desde la carpeta principal del proyecto:

```powershell
.\mvnw.cmd spring-boot:run
```

La API estará disponible en:

`http://localhost:8080`

## Documentación de la API

El proyecto utiliza Swagger / OpenAPI para documentar y probar los endpoints.

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

Especificación OpenAPI:

`http://localhost:8080/v3/api-docs`

La configuración contempla autenticación mediante Bearer Token JWT.

## Endpoints principales

Todos los recursos utilizan el prefijo `/api/v1`.

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/auth/register` | Registrar usuario |
| POST | `/auth/login` | Iniciar sesión |
| POST | `/auth/refresh` | Renovar token |
| POST | `/auth/logout` | Cerrar sesión |

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/productos` | Listar productos |
| GET | `/productos/ofertas` | Consultar ofertas |
| GET | `/productos/{id}` | Obtener producto |
| POST | `/productos` | Crear producto |
| PUT | `/productos/{id}` | Actualizar producto |
| DELETE | `/productos/{id}` | Eliminar producto |

### Categorías

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/categorias` | Listar categorías |
| GET | `/categorias/{id}` | Obtener categoría |
| POST | `/categorias` | Crear categoría |
| PUT | `/categorias/{id}` | Actualizar categoría |
| DELETE | `/categorias/{id}` | Eliminar categoría |

### Usuarios

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/usuarios` | Listar usuarios |
| GET | `/usuarios/{id}` | Obtener usuario |
| POST | `/usuarios` | Crear usuario |
| PUT | `/usuarios/{id}` | Actualizar usuario |
| DELETE | `/usuarios/{id}` | Eliminar usuario |

### Boletas

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/boletas` | Crear boleta |
| GET | `/boletas` | Listar boletas |
| GET | `/boletas/mis-boletas` | Consultar boletas del usuario autenticado |
| GET | `/boletas/usuario/{usuarioId}` | Consultar boletas por usuario |
| GET | `/boletas/{id}` | Obtener boleta |
| GET | `/boletas/reportes` | Consultar reportes |

Para utilizar las rutas protegidas, enviar el token JWT mediante el encabezado:

`Authorization: Bearer <token>`

## Estructura del proyecto

```text
src/
└── main/
    ├── java/com/swagvynil/swag_vynil_backend/
    │   ├── config/        # Configuración e inicialización
    │   ├── controller/    # Controladores REST
    │   ├── dto/           # Objetos de transferencia de datos
    │   ├── model/         # Entidades y modelos
    │   ├── repository/    # Acceso a datos
    │   ├── security/      # Seguridad y autenticación JWT
    │   ├── service/       # Lógica de negocio
    │   └── validation/    # Validaciones personalizadas
    └── resources/
        └── application.properties
```

## Seguridad y validaciones

El backend incorpora:

- Autenticación mediante JWT.
- Protección de rutas mediante Spring Security.
- Gestión de tokens y lista de revocación.
- Validaciones de datos de entrada.
- Validación de RUN chileno mediante módulo 11.
- Manejo global de excepciones.
- Expiración de tokens configurada en una hora.

## Pruebas y cobertura

Ejecutar las pruebas y generar el informe de cobertura:

```powershell
.\mvnw.cmd clean verify
```

Ejecutar únicamente las pruebas:

```powershell
.\mvnw.cmd test
```

El proyecto utiliza JUnit para las pruebas automatizadas y JaCoCo para medir la cobertura del código.

Informe HTML:

`target/site/jacoco/index.html`

## Autoría

Proyecto académico Swag Vynil.

Desarrollo Fullstack II - Duoc UC.
