# unox2ia · Quinielas

Aplicación de apoyo a los pronósticos de la quiniela de fútbol. Recoge los datos de los partidos de una API de
fútbol y usa la IA (Claude) para proponer 1X2 razonados, con sugerencias de dobles y triples.

Hecha con **OpenXava 7.7.3**, **Java 17** y **PostgreSQL**, siguiendo el estándar común de aplicaciones de
gestión web adaptado en [docs/adr/0001-adaptacion-del-estandar.md](docs/adr/0001-adaptacion-del-estandar.md).

## Requisitos

- JDK 17
- Maven 3
- PostgreSQL con la base de datos `postgres`. Las tablas van al esquema `dutrilla_quin`, que el lanzador crea
  al arrancar si no existe
- La librería `com.dutrilla:LibreriaGeneral:2.0` instalada en el repositorio Maven local
  (`mvn install` en el proyecto `LibreriaGeneral`)

## Configuración

La conexión a la base de datos y la API key se leen de variables de entorno, nunca del código:

| Variable | Por defecto |
|---|---|
| `UNOX2IA_DB_URL` | `jdbc:postgresql://localhost:5432/postgres` |
| `UNOX2IA_DB_USER` | `postgres` |
| `UNOX2IA_DB_PASSWORD` | Obligatoria |
| `UNOX2IA_TUTIPLAY_API_KEY` | Obligatoria para cargar jornadas. Se crea gratis en Tutiplay (Mi cuenta › API Keys, nivel READ) |

Los partidos de cada jornada se leen de la API de [Tutiplay](https://www.tutiplay.com/developers/referencia/quiniela).

## Arrancar en local

1. Compila: `mvn package`
2. Define `UNOX2IA_DB_PASSWORD` y ejecuta la clase `com.dutrilla.unox2ia.run.unox2ia`
   (desde el IDE: botón derecho › Run).
3. Abre <http://localhost:8090/unox2ia> e inicia sesión con `admin` / `admin`.

El puerto se cambia en `applicationPort` de `src/main/resources/xava.properties`.

## Documentación

- Decisiones de arquitectura: [docs/adr](docs/adr)
- Convenciones para la IA: [CLAUDE.md](CLAUDE.md)
