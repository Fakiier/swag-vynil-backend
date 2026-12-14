# Swag Vynil - Backend



API REST para la gestión de productos, categorías, usuarios y boletas de Swag Vynil.



## Tecnologías

\- Java 21

\- Spring Boot 4.2.0

\- Spring Data JPA

\- Spring Security y JWT

\- MySQL

\- Swagger / OpenAPI

\- Maven

\- JUnit y JaCoCo



## Requisitos

\- Java JDK 21

\- MySQL Server

\- Git (opcional)



El proyecto incluye Maven Wrapper, por lo que no es necesario instalar Maven globalmente.

## Variables de entorno

El backend necesita la variable `JWT_SECRET` (texto de al menos 32 caracteres) para firmar los tokens.
No está en el repositorio a propósito.

PowerShell:

```powershell
$env:JWT_SECRET="un-texto-largo-de-minimo-32-caracteres"
.\mvnw spring-boot:run
```

En IntelliJ: Run → Edit Configurations → Environment variables → `JWT_SECRET=...`

Los tests no la necesitan (usan su propia clave en `src/test/resources`).

Si MySQL usa otro puerto, cambia el 3306 en `spring.datasource.url` de `application.properties`.
La base `swag_vynil` debe existir antes de arrancar (`CREATE DATABASE swag_vynil CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`).

## Instalación y configuración



Clonar el repositorio:



```bash

git clone https://github.com/Fakiier/swag-vynil-backend.git

cd swag-vynil-backend

