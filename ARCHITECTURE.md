# ARCHITECTURE.md

Documento transversal: no cambia por feature. Complementa a `AGENTS.md` (convenciones de código) con el dominio y la arquitectura del sistema. Los diagramas de detalle están en [`docs/diagramas.md`](docs/diagramas.md).

## 1. Descripción general

Archivo Digital es un monolito Spring Boot con una única base de datos (H2) que cataloga piezas físicas y sus digitalizaciones. Expone APIs REST para:

- dar de alta piezas,
- asociarles digitalizaciones (una url con una descripción),
- catalogarlas con tags de un conjunto administrable,
- buscar piezas por nombre, descripción, fecha y tag.

La visualización es un bot de Telegram que usa esas mismas búsquedas.

## 2. Actores y sistemas

- **Archivista:** carga piezas y digitalizaciones y las cataloga.
- **Administrador:** mantiene el conjunto de tags en tiempo de ejecución.
- **Usuario del bot:** consulta el archivo desde Telegram.
- **Telegram:** sistema externo. El bot lo consulta por long polling.

## 3. Alcance

**Dentro de alcance:**

- Digitalización: alta de piezas y asociación de digitalizaciones.
- Catalogación: ABM de tags y asociar o quitar tags de una digitalización.
- Disponibilización: búsqueda de piezas combinable y paginada.
- Visualización: bot de Telegram.

**Fuera de alcance:** pantallas web, autenticación y roles, y los extras opcionales (Render con Postgres, OCR y etiquetado automático, carga batch desde CSV).

## 4. Glosario de dominio

| Término           | Código          | Significado                                                          |
| ----------------- | --------------- | -------------------------------------------------------------------- |
| Pieza             | `Piece`         | Material físico del archivo, con nombre, descripción y fecha de alta |
| Digitalización    | `Digitization`  | Recurso digital de una pieza: una url y una descripción              |
| Tag               | `Tag`           | Etiqueta de un conjunto cerrado que se asocia a las digitalizaciones |
| Catalogación      | `TagService`, `DigitizationService` | Asociar tags a las digitalizaciones               |
| Disponibilización | `SearchService` | Búsqueda de piezas sobre el archivo                                  |

## 5. Vista C4: Contexto (Nivel 1)

```mermaid
C4Context
    title Contexto del sistema
    Person(archivista, "Archivista / Administrador", "Carga piezas, digitalizaciones y tags")
    Person(usuario, "Usuario", "Consulta el archivo desde Telegram")
    System(archivo, "Archivo Digital", "Cataloga piezas y digitalizaciones y permite buscarlas")
    System_Ext(telegram, "Telegram", "Plataforma de mensajería")
    Rel(archivista, archivo, "Usa las APIs REST")
    Rel(usuario, telegram, "Envía búsquedas")
    Rel(archivo, telegram, "Lee mensajes y responde")
```

## 6. Vista C4: Contenedores (Nivel 2)

```mermaid
C4Container
    title Contenedores
    Person(archivista, "Archivista / Administrador")
    System_Ext(telegram, "Telegram")
    System_Boundary(sistema, "Archivo Digital") {
        Container(app, "Aplicación monolítica", "Java 21, Spring Boot", "APIs REST y bot de Telegram")
        ContainerDb(db, "Base de datos", "H2 en memoria", "Piezas, digitalizaciones y tags")
    }
    Rel(archivista, app, "Usa", "HTTP/JSON")
    Rel(app, db, "Lee y escribe", "JPA")
    Rel(app, telegram, "Atiende búsquedas", "Bot API, long polling")
```

La aplicación sigue las capas de Fowler: presentación (`controller`, `bot`), servicio (`service`), dominio (`model`) y fuente de datos (`repository`). Los `dto` son el contrato entre la presentación y el servicio. El detalle está en [`docs/diagramas.md`](docs/diagramas.md#2-diagrama-de-arquitectura-capas-de-fowler).

## 7. Decisiones de diseño

- **DTOs en la frontera.** Los controllers reciben y devuelven `record`s. Así un cliente no puede mandar un `id` y pisar una entidad, y el modelo puede cambiar sin romper la API.
- **Búsqueda en la base y paginada.** La consigna dice que van a ser muchas piezas. Los filtros se combinan con `Specification` en una sola consulta (el tag es un `EXISTS` sobre las digitalizaciones), el tamaño de página tiene un máximo de 50, y `@BatchSize` evita una consulta por pieza al traer digitalizaciones y tags.
- **Reglas de negocio en el modelo.** `Digitization.addTag/removeTag` lanzan `TagAlreadyAssignedException` y `TagNotAssignedException`. Las reglas que necesitan la base (nombre de tag único sin distinguir mayúsculas, no borrar un tag en uso) las valida el service. Todas responden 409.
- **Tags administrables.** Se pueden crear, renombrar y borrar. Un tag en uso no se puede borrar: primero hay que quitárselo a las digitalizaciones.
- **Bot por long polling.** No necesita una url pública. Solo arranca si está definido `TELEGRAM_BOT_TOKEN`.

## 8. Próximos pasos

Ver [`Backlog.md`](Backlog.md).

## 9. Referencias

- Convenciones de código: [`AGENTS.md`](AGENTS.md).
