<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:4B2638,100:D7EF4A&animation=fadeIn&height=120&section=header"/>

# Pase

Escandallos y carta adaptada a alérgenos para restaurantes pequeños.

[![CI](https://img.shields.io/github/actions/workflow/status/JosseGonnza/pase/ci.yml?branch=main&style=flat-square&label=CI&logo=githubactions&logoColor=white)](https://github.com/JosseGonnza/pase/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-4B2638?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 4.2](https://img.shields.io/badge/Spring_Boot-4.2-4B2638?style=flat-square&logo=springboot&logoColor=white)
![PostgreSQL 18](https://img.shields.io/badge/PostgreSQL-18-4B2638?style=flat-square&logo=postgresql&logoColor=white)

Una receta, tres lectores: la cocina ve el coste real de cada plato, y la sala y el cliente, una carta pública filtrada por alérgenos.

> En desarrollo. Proyecto intermodular del Grado Superior en Desarrollo de Aplicaciones Web (DAW), curso 2026-2027.

## Qué hace

| Quién | Qué ve |
|---|---|
| 🍳 Cocina | El escandallo a partir del albarán: rendimiento, coste por ración, food cost y margen. Si cambia el precio de un ingrediente, se recalculan todos los platos que lo usan y los que bajan del objetivo se marcan en rojo |
| 🧑‍🍳 Sala | La carta pública, con los alérgenos de cada plato y la elaboración de la que vienen |
| 🍽️ Cliente | Una carta desde un QR, sin registro. Marca sus alérgenos y cada plato aparece como ✅ apto, 🔄 apto si lo pide sin… o ❌ no apto |

## Estado

- [x] Esqueleto del backend: Spring Boot, PostgreSQL con Docker Compose, Flyway y Testcontainers
- [x] Integración continua: compilación y tests en cada push
- [x] Dominio del escandallo
  - [x] Ingredientes: formato de compra, rendimiento y alérgenos
  - [x] Elaboraciones: recetas anidadas, alérgenos heredados y detección de ciclos
  - [x] Platos: coste por ración, food cost, margen y objetivo
  - [x] Platos: líneas que se pueden quitar, alternativas y publicación
- [x] Persistencia: entidades JPA, migraciones con Flyway y aislamiento entre restaurantes con `@TenantId`
- [x] API pública de la carta: platos publicados por categoría, con los alérgenos de cada línea y sus alternativas, sin costes
- [x] Inicio de sesión: cookie de sesión HttpOnly, protección CSRF y contraseñas con BCrypt. Cada petición trabaja solo con los datos del restaurante de la sesión
- [x] API privada de gestión: ingredientes, elaboraciones, categorías, platos con su panel de márgenes y ajustes del restaurante
- [x] Datos de demostración: dos restaurantes con su carta, con el perfil `demo`
- [ ] Pantallas de gestión y carta pública
- [ ] Despliegue

## Cómo se construye

El dominio se escribe con TDD y el historial lo refleja: cada commit 🔴 añade un test que falla y el 🟢 siguiente lo hace pasar. Los commits 🧪 añaden casos límite que ya pasaban, y los 🔧 refactorizan sin cambiar el comportamiento.

El núcleo del escandallo es Java puro, sin framework ni base de datos, así que sus tests tardan milisegundos. Ingredientes y elaboraciones son los dos un `Component` (patrón Composite): así el coste y los alérgenos recorren las recetas anidadas sin casos especiales.

## Tecnologías

| | |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, Flyway, Maven |
| Base de datos | PostgreSQL 18 |
| Tests | JUnit 5, AssertJ, Testcontainers |
| Frontend (previsto) | Astro, TypeScript y Tailwind, servido por Spring desde el mismo origen |
| CI | GitHub Actions |

## Cómo arrancarlo

Requisitos: JDK 21 y Docker.

```bash
cd backend
./mvnw spring-boot:run   # levanta PostgreSQL desde compose.yaml y después la aplicación
./mvnw verify            # tests unitarios y de integración
```

Con la aplicación en marcha, la documentación de la API está en http://localhost:8080/swagger-ui/index.html.

Para arrancarla con datos de demostración (Brunch Club y Menu House), con una contraseña elegida para las dos cuentas de prueba:

```bash
PASE_DEMO_PASSWORD='elige-una' ./mvnw spring-boot:run -Dspring-boot.run.profiles=demo
```

Cuentas: `chef@brunch-club.example` y `cocina@menu-house.example`.

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:D7EF4A,100:4B2638&height=80&section=footer"/>
