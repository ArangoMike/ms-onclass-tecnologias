# ms-onclass-tecnologias

Microservicio que administra las tecnologías.

Forma parte de On-Class, una plataforma para organizar bootcamps de tecnología.

## Tecnologías

Java 21, Spring Boot 4.2, WebFlux, R2DBC, PostgreSQL, Flyway y Gradle multimódulo, a partir del [Scaffold Clean Architecture de Bancolombia](https://github.com/bancolombia/scaffold-clean-architecture).

## Estructura

| Módulo | Responsabilidad |
|---|---|
| `domain/model` | Modelos y puertos de salida (`gateways`) |
| `domain/usecase` | Casos de uso; solo depende de `model` |
| `infrastructure/entry-points` | Adaptadores de entrada |
| `infrastructure/driven-adapters` | Adaptadores de salida |
| `applications/app-service` | Arranque, configuración y ensamblaje de los módulos |

## Levantar el servicio

Requiere JDK 21 y Docker.

1. Copia `.env.example` como `.env` y completa el usuario y la contraseña de la base, y la ruta de la llave pública RSA que verifica los tokens. El archivo `.env` no se versiona.
2. Levanta PostgreSQL:

   ```bash
   docker compose up -d --wait
   ```

3. Arranca el servicio. Flyway crea las tablas:

   ```bash
   ./gradlew bootRun
   ```

El servicio queda en `http://localhost:8081`, PostgreSQL en el puerto 5433 y la documentación en `http://localhost:8081/swagger-ui.html`.

## Endpoints

| Método | Ruta | Rol | Descripción |
|---|---|---|---|
| POST | `/api/v1/technologies` | `ADMIN` | Registra una tecnología |
| GET | `/api/v1/technologies?ids=1,2,3` | `ADMIN` | Devuelve id y nombre de las tecnologías que existen y omite las demás |

El token es un JWT firmado con RS256 que lleva el rol en el claim `roles`, por ejemplo `["ADMIN"]`.

| Estado | Cuándo |
|---|---|
| 200 | Consulta correcta, aunque no exista ninguna |
| 201 | Tecnología registrada |
| 400 | Cuerpo inválido, campo vacío, nombre de más de 50 caracteres o descripción de más de 90, o `ids` ausente o no numérico |
| 401 | Token ausente, inválido o vencido |
| 403 | El usuario no es administrador |
| 409 | El nombre ya existe, sin distinguir mayúsculas |
| 415 | El contenido no es JSON |

Los errores tienen la forma `{"code": "...", "message": "..."}`.

## Decisiones

- **Rutas versionadas:** los endpoints de negocio cuelgan de `/api/v1`, así un cambio incompatible puede salir en `/api/v2` sin romper a quien ya consume la API.
- **Reglas en el dominio:** la obligatoriedad y las longitudes se validan en `Technology`, sin repetirlas en el DTO.
- **Nombre único en dos niveles:** el caso de uso consulta antes de guardar y un índice único sobre `lower(name)` cubre las peticiones simultáneas. Ambos responden 409.
- **Consulta por varios ids:** quien valida un conjunto de tecnologías hace una sola llamada en lugar de una por id.
- **Sin bloqueos al atender peticiones:** todo el flujo usa `Mono`. Flyway usa JDBC solo durante el arranque.
- **Sin sesión:** cada petición se autentica con su token.

## Compilar y probar

```bash
./gradlew build
```

Los tests unitarios cubren las reglas de negocio y la compilación incluye los tests de arquitectura. Para validar las dependencias entre módulos:

```bash
./gradlew validateStructure
```
