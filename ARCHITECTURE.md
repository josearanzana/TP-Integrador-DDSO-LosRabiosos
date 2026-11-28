# ARCHITECTURE.md

Documento transversal (no cambia por feature/iteración). Complementa a `AGENTS.md`
(convenciones de código) con la descripción del dominio y la arquitectura general del sistema.

## 1. Descripción general

Archivo Digital es un monolito Spring Boot con una única base de datos (H2) que
cataloga piezas físicas y sus digitalizaciones. Expone APIs REST para cargar
piezas, asociarles digitalizaciones (una url con una descripción), etiquetarlas
con tags y buscar piezas por nombre, descripción, fecha y tag. La visualización
es un bot de Telegram que usa esas búsquedas (pendiente).

## 2. Actores y sistemas

- **Archivista:** carga piezas, digitalizaciones y tags, y los asocia.
- **Usuario del bot:** consulta el archivo desde Telegram.
- **Telegram:** sistema externo desde el que se usa el bot.

## 3. Alcance y fuera de alcance

**Dentro de alcance:**

- Alta de piezas y asociación de digitalizaciones.
- Catalogación con tags de un conjunto administrable.
- Búsqueda de piezas por nombre, descripción, fecha y tag.
- Bot de Telegram para buscar y mostrar resultados (pendiente).

**Fuera de alcance:**

- Pantallas web.
- Autenticación y roles.
- OCR y etiquetado automático con servicios externos.
- Despliegue en Render con Postgres.

## 4. Glosario de dominio

| Término           | Significado                                                          |
| ----------------- | -------------------------------------------------------------------- |
| Pieza             | Material físico del archivo, con nombre, descripción y fecha de alta |
| Digitalización    | Recurso digital de una pieza: una url y una descripción              |
| Tag               | Etiqueta de un conjunto cerrado que se asocia a las digitalizaciones |
| Catalogación      | Asociar tags a las digitalizaciones                                  |
| Disponibilización | Búsqueda de piezas sobre el archivo                                  |

## 5. Vista C4 — Contexto (Nivel 1)

```mermaid
C4Context
    title Contexto del sistema
    Person(archivista, "Archivista", "Carga piezas, digitalizaciones y tags")
    Person(usuario, "Usuario", "Consulta el archivo desde Telegram")
    System(archivo, "Archivo Digital", "Cataloga piezas y digitalizaciones y permite buscarlas")
    System_Ext(telegram, "Telegram", "Plataforma de mensajería")
    Rel(archivista, archivo, "Usa las APIs REST")
    Rel(usuario, telegram, "Envía búsquedas")
    Rel(archivo, telegram, "Lee mensajes y responde (bot, pendiente)")
```

## 6. Vista C4 — Contenedores (Nivel 2)

```mermaid
C4Container
    title Contenedores
    Person(archivista, "Archivista")
    System_Ext(telegram, "Telegram")
    System_Boundary(sistema, "Archivo Digital") {
        Container(app, "Aplicación monolítica", "Java 21, Spring Boot", "APIs REST de digitalización, catalogación y disponibilización; bot de Telegram (pendiente)")
        ContainerDb(db, "Base de datos", "H2 en memoria", "Piezas, digitalizaciones y tags")
    }
    Rel(archivista, app, "Usa", "HTTP/JSON")
    Rel(app, db, "Lee y escribe", "JPA")
    Rel(app, telegram, "Atiende búsquedas", "Bot API")
```

La aplicación sigue las capas de Fowler:

- **controllers:** reciben HTTP y delegan en el service, sin lógica de negocio.
- **services:** orquestan, buscan entidades y persisten (`@Transactional` en los
  métodos que modifican datos).
- **repositories:** acceso a datos con Spring Data JPA.
- **models:** entidades JPA.
- **exception:** `ResourceNotFoundException` y `GlobalExceptionHandler`, que traduce
  "no encontrado" a un 404.

## 7. Diagrama de clases de dominio

```mermaid
classDiagram
    class Pieza {
        Long id
        String nombre
        String descripcion
        LocalDate fechaAlta
    }
    class Digitalizacion {
        Long id
        String url
        String descripcion
    }
    class Tag {
        Long id
        String nombre
    }
    Pieza "1" -- "*" Digitalizacion : digitalizaciones
    Digitalizacion "*" --> "*" Tag : tags
```

## 8. Preguntas abiertas / próximos pasos

- Implementar el bot de Telegram.
- Paginar las búsquedas y permitir combinar filtros.
- Editar y borrar tags.
- Devolver las digitalizaciones dentro de cada pieza.
- Una fecha con formato inválido devuelve 500 en vez de 400.

## 9. Referencias

- Convenciones de código: [`AGENTS.md`](AGENTS.md).
