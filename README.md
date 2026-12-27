# ms-onclass-tecnologias

Microservicio que administra las tecnologías.

Forma parte de On-Class, una plataforma para organizar bootcamps de tecnología.

## Tecnologías

Java 21, Spring Boot 4.2, programación reactiva con Reactor y Gradle multimódulo, a partir del [Scaffold Clean Architecture de Bancolombia](https://github.com/bancolombia/scaffold-clean-architecture).

## Estructura

| Módulo | Responsabilidad |
|---|---|
| `domain/model` | Modelos y puertos de salida (`gateways`) |
| `domain/usecase` | Casos de uso; solo depende de `model` |
| `infrastructure/entry-points` | Adaptadores de entrada |
| `infrastructure/driven-adapters` | Adaptadores de salida |
| `applications/app-service` | Arranque, configuración y ensamblaje de los módulos |

## Compilar y probar

Requiere JDK 21.

```bash
./gradlew build
```

La compilación incluye los tests de arquitectura. Para validar las dependencias entre módulos:

```bash
./gradlew validateStructure
```
