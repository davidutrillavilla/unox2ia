# ADR-0001: Adaptación del estándar común a unox2ia

- **Estado:** Aceptada
- **Fecha:** 06/12/2026
- **Autores:** David Utrilla, con Claude Code
- **Aprobada por:** David Utrilla

## Contexto

unox2ia es una aplicación de apoyo a los pronósticos de la quiniela de fútbol: recoge datos de partidos
de una API de fútbol y usa la IA (Claude) para proponer 1X2 razonados.

El estándar común de aplicaciones de gestión web de Gestión 400 (v0.2) está pensado para aplicaciones de la
administración pública: multi-entidad, ENS, RGPD, Keycloak, integraciones con la AGE. Además depende de la
librería interna `g400-core`, que no está disponible para este proyecto.

## Decisión

Se aplica el estándar en todo lo que afecta a la arquitectura y la calidad del código. Se sustituye
`g400-core` por la librería propia `LibreriaGeneral` y se dejan fuera las partes propias de la
administración pública.

| Parte del estándar | Decisión |
|---|---|
| Arquitectura por módulos, flujo de una acción, DTO con `@SuperBuilder`, DAO y util como `enum` con `INSTANCE`, sin `@Formula`, Lombok, test por servicio, ArchUnit, Flyway, i18n, ADR, Conventional Commits | Se aplica tal cual |
| Núcleo común `g400-core` | Se usa `com.dutrilla:LibreriaGeneral:2.0` (`OXServiceAction`, `UtilDao`, validadores). Lo que falte se añade en el paquete `shared` del proyecto |
| Base de datos | PostgreSQL local: esquema `dutrilla_quin` en la base de datos `postgres`, junto a los de las otras aplicaciones. En local, las tablas las genera OpenXava (`update`) y el lanzador local crea el esquema si no existe (la actualización de OpenXava no crea esquemas); Flyway se introduce con la primera migración |
| Keycloak, multi-entidad, ENS y RGPD, Cl@ve, Db2, integraciones con la AGE | Fuera de alcance |
| Tema visual corporativo | Fuera de alcance: se usa el tema por defecto de OpenXava |
| CI/CD, SonarQube, imagen Docker, Testcontainers | Se aplaza a una fase posterior (no hay Docker en el equipo de desarrollo) |

## Alternativas consideradas

| Alternativa | A favor | En contra |
|---|---|---|
| Usar `LibreriaGeneral` (elegida) | Es la librería real, ya probada en otras aplicaciones y con OpenXava 7.7.3 y Java 17 | Su `OXServiceAction` invoca al servicio con `invokeService()` y recibe un `Response`, no exactamente el ciclo `setUp()` → DTO del estándar |
| Versión mínima propia en `shared` | Firmas idénticas a las del estándar | Duplica código que ya existe en `LibreriaGeneral` |
| Aplicar el estándar completo | Máxima coherencia con el resto de aplicaciones | Mucho trabajo sin valor para esta aplicación (multi-entidad, Keycloak, ENS) |

## Consecuencias

- Ganamos una base de código ordenada según el estándar sin la carga de las piezas de la administración pública.
- La aplicación usa un único usuario local (`naviox-users.properties`). No es apta para publicarse en internet sin añadir autenticación.
- Las acciones siguen el ciclo de `OXServiceAction` de `LibreriaGeneral`; si la librería cambia su firma, hay que adaptar las acciones.
- Para aplicar la parte aplazada (Testcontainers, CI) hace falta instalar Docker.

## Relación con el estándar

Aplica los apartados 03 (arquitectura) y 06 (calidad y pruebas). Se desvía de los apartados 04 (`g400-core`,
Keycloak, Db2), 05 (seguridad y cumplimiento) y 07 (CI/CD y Docker) por los motivos de arriba.
