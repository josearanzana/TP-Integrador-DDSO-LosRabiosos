# Diagramas

## 1. Diagrama de clases de dominio

Las reglas de negocio propias del objeto viven en la entidad, por ejemplo no repetir un tag en una digitalización. Las que necesitan consultar la base, como que el nombre de un tag no esté usado, quedan en el service.

```mermaid
classDiagram
    class Piece {
        Long id
        String name
        String description
        LocalDate creationDate
        addDigitization(Digitization)
    }
    class Digitization {
        Long id
        String url
        String description
        addTag(Tag)
        removeTag(Tag)
        hasTag(Tag) boolean
    }
    class Tag {
        Long id
        String name
    }
    class TagAlreadyAssignedException
    class TagNotAssignedException
    Piece "1" -- "*" Digitization : digitizations
    Digitization "*" --> "*" Tag : tags
    Digitization ..> TagAlreadyAssignedException : lanza
    Digitization ..> TagNotAssignedException : lanza
```

## 2. Diagrama de arquitectura (capas de Fowler)

Es un monolito: un solo componente Spring Boot y una sola base. Hay dos presentaciones (la API REST y el bot) que usan la misma capa de servicio.

```mermaid
flowchart TD
    Http["Cliente HTTP"]
    Tg["Telegram"]
    subgraph App["Monolito Spring Boot"]
        direction TB
        subgraph P["Presentación"]
            C["controller<br/>PieceController, DigitizationController, TagController"]
            B["bot<br/>TelegramBot, BotCommandHandler"]
        end
        D["dto<br/>*RequestDTO, *ResponseDTO, PageResponseDTO"]
        S["service (capa de servicio)<br/>PieceService, DigitizationService, TagService, SearchService"]
        M["model (dominio)<br/>Piece, Digitization, Tag + model/exceptions"]
        R["repository (fuente de datos)<br/>PieceRepository + PieceSpecifications, DigitizationRepository, TagRepository"]
        E["exception<br/>ResourceNotFoundException, GlobalExceptionHandler"]
    end
    DB[("H2")]
    Http --> C
    Tg <--> B
    C --> S
    B --> S
    C -.usa.-> D
    S -.mapea a.-> D
    S --> M
    S --> R
    R --> DB
    E -.traduce errores a HTTP.-> Http
```

| Capa       | Paquete              | Responsabilidad                                                                 |
| ---------- | -------------------- | ------------------------------------------------------------------------------- |
| Presentación | `controller`, `bot` | Traducen HTTP o un comando de Telegram en una llamada al service. Sin lógica de negocio |
| Transporte | `dto`                | `record`s de entrada y salida. Ninguna entidad sale de la capa de servicio       |
| Servicio   | `service`            | Orquesta: busca entidades, invoca las reglas del modelo, persiste y mapea a DTO. Transacciones |
| Dominio    | `model`              | Entidades JPA con sus invariantes, y excepciones de negocio (`model/exceptions`) |
| Datos      | `repository`         | Spring Data JPA. `PieceSpecifications` arma la búsqueda combinada               |
| Errores    | `exception`          | "No encontrado" y el `@RestControllerAdvice` que mapea todo a 400/404/409        |

Cada service corresponde a un proceso del Archivo Digital:

| Proceso           | Service                                   |
| ----------------- | ----------------------------------------- |
| Digitalización    | `PieceService`, `DigitizationService`     |
| Catalogación      | `TagService`, `DigitizationService` (asociar tags) |
| Disponibilización | `SearchService`                           |
| Visualización     | bot (`BotCommandHandler`) sobre `SearchService` |

## 3. Diagrama de base de datos

```mermaid
erDiagram
    PIECES {
        bigint id PK
        varchar name
        varchar description
        date creation_date "indexada"
    }
    DIGITIZATIONS {
        bigint id PK
        varchar url
        varchar description
        bigint piece_id FK
    }
    TAGS {
        bigint id PK
        varchar name "unique"
    }
    DIGITIZATION_TAGS {
        bigint digitization_id PK,FK
        bigint tag_id PK,FK
    }
    PIECES ||--o{ DIGITIZATIONS : tiene
    DIGITIZATIONS ||--o{ DIGITIZATION_TAGS : ""
    TAGS ||--o{ DIGITIZATION_TAGS : ""
```

`DIGITIZATION_TAGS` es la tabla intermedia de la relación muchos a muchos entre digitalizaciones y tags.

## 4. Diagramas de secuencia

Cada participante indica entre corchetes la capa a la que pertenece.

### 4.1 Catalogar: asociar un tag a una digitalización

```mermaid
sequenceDiagram
    actor Cliente
    participant C as DigitizationController<br/>[controller]
    participant S as DigitizationService<br/>[service]
    participant DR as DigitizationRepository<br/>[repository]
    participant TR as TagRepository<br/>[repository]
    participant D as Digitization<br/>[model]
    participant H as GlobalExceptionHandler<br/>[exception]

    Cliente->>C: POST /digitizations/{id}/tags/{tagId}
    C->>S: addTag(id, tagId)
    S->>DR: findById(id)
    S->>TR: findById(tagId)
    alt la digitalización o el tag no existen
        S-->>H: ResourceNotFoundException
        H-->>Cliente: 404 {"error": ...}
    else existen
        S->>D: addTag(tag)
        alt ya tenía el tag
            D-->>H: TagAlreadyAssignedException
            H-->>Cliente: 409 {"error": ...}
        else
            S->>DR: save(digitization)
            S->>S: DtoMapper.toDigitizationDto
            S-->>C: DigitizationResponseDTO
            C-->>Cliente: 200
        end
    end
```

### 4.2 Disponibilizar: búsqueda combinada y paginada

```mermaid
sequenceDiagram
    actor Cliente
    participant C as PieceController<br/>[controller]
    participant S as SearchService<br/>[service]
    participant PS as PieceSpecifications<br/>[repository]
    participant PR as PieceRepository<br/>[repository]
    participant DB as H2

    Cliente->>C: GET /pieces?tag=prensa&from=2026-11-01&page=0&size=10
    C->>S: searchPieces(PieceSearchRequestDTO)
    S->>PS: createdFrom(from), hasTag("prensa")
    PS-->>S: Specification combinada con AND
    S->>S: PageRequest (tamaño máximo 50)
    S->>PR: findAll(spec, pageable)
    PR->>DB: SELECT ... WHERE ... AND EXISTS(...) LIMIT 10 + COUNT
    DB-->>PR: filas de la página
    PR-->>S: Page<Piece>
    S->>S: DtoMapper.toPieceDto (digitalizaciones en lote, @BatchSize)
    S-->>C: PageResponseDTO<PieceResponseDTO>
    C-->>Cliente: 200
```

### 4.3 Visualizar: búsqueda desde el bot de Telegram

```mermaid
sequenceDiagram
    actor Usuario
    participant T as Telegram
    participant TB as TelegramBot<br/>[presentación]
    participant H as BotCommandHandler<br/>[presentación]
    participant S as SearchService<br/>[service]

    Usuario->>T: /tag prensa
    loop long polling
        TB->>T: getUpdates(offset)
    end
    T-->>TB: mensaje "/tag prensa"
    TB->>H: reply("/tag prensa")
    H->>S: searchPieces(tag="prensa", size=5)
    S-->>H: PageResponseDTO
    H->>H: formatea piezas y urls
    H-->>TB: texto
    TB->>T: sendMessage(chatId, texto)
    T-->>Usuario: resultados
```

### 4.4 Administrar tags: borrar un tag

```mermaid
sequenceDiagram
    actor Admin
    participant C as TagController<br/>[controller]
    participant S as TagService<br/>[service]
    participant TR as TagRepository<br/>[repository]
    participant DR as DigitizationRepository<br/>[repository]

    Admin->>C: DELETE /tags/{id}
    C->>S: delete(id)
    S->>TR: findById(id)
    S->>DR: existsByTagsId(id)
    alt alguna digitalización lo usa
        S-->>Admin: 409 TagInUseException
    else no se usa
        S->>TR: delete(tag)
        C-->>Admin: 204
    end
```
