# CLAUDE.md

- Responde siempre en español.
- Trabaja por fases: propón cada fase, espera la aprobación, haz solo esa fase y para a revisar antes de la siguiente.

## Estándar

Este proyecto sigue el **Estándar común de aplicaciones de gestión web (Gestión 400) v0.2**, en la carpeta
de Google Drive `CLAUDE/estandares`, con las adaptaciones de
[docs/adr/0001-adaptacion-del-estandar.md](docs/adr/0001-adaptacion-del-estandar.md).

Reglas obligatorias que más afectan al código:

- **Paquetes por módulo:** `com.dutrilla.unox2ia.<modulo>.{model, actions, dto, service, dao, util, calculators, validators, api, integration}`. Lo común va en `com.dutrilla.unox2ia.shared`.
- **Flujo de una acción:** la acción extiende `OXServiceAction` de `LibreriaGeneral`, solo recoge los datos de la vista en un DTO y llama al servicio. Toda la lógica de negocio va en el servicio.
- **Dependencias permitidas:** `actions → dto, service` · `api → dto, service` · `service → dto, dao, util, integration, model` · `dao → model`.
- **DAO y util:** `enum` con una única constante `INSTANCE`, sin estado mutable; el `EntityManager` se pide en cada llamada con `XPersistence.getManager()`.
- **DTO:** `@Getter` + `@SuperBuilder`, campos `private final`; `@Jacksonized` si los usa la API.
- **Prohibido:** `@Formula` en entidades, `float`/`double` para importes (usar `BigDecimal`), `java.util.Date` (usar `java.time`), consultas concatenando texto.
- **Logs:** `@Slf4j` de Lombok; nunca datos personales ni claves.
- **Tests:** cada `XxxService` tiene su `XxxServiceTest` con todos sus métodos públicos.
- **Textos:** en `src/main/resources/i18n`, nunca escritos en el código.
- **Secretos** (base de datos, claves de API) solo en variables de entorno.
- **Commits:** Conventional Commits en castellano, p. ej. `feat(partidos): importar jornada desde la API`.
- **Decisiones** que se aparten del estándar: nuevo ADR en `docs/adr/`.

## Arrancar

Ver [README.md](README.md). JDK 17 en `~/.jdks/openjdk-17.0.2`; la app escucha en el puerto 8090.
