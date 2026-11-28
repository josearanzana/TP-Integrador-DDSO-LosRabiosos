# Diagramas

## 1. Diagrama de clases de dominio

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
        agregarTag(Tag)
    }
    class Tag {
        Long id
        String nombre
    }
    Pieza "1" -- "*" Digitalizacion : digitalizaciones
    Digitalizacion "*" --> "*" Tag : tags
```

## 2. Diagrama de arquitectura (capas)

```mermaid
flowchart TD
    Cliente["Cliente HTTP / Bot de Telegram"]
    subgraph Monolito["Aplicación Spring Boot"]
        direction TB
        C["controllers<br/>PiezaController, DigitalizacionController, TagController"]
        S["services<br/>PiezaService, DigitalizacionService, TagService"]
        R["repositories<br/>PiezaRepository, DigitalizacionRepository, TagRepository"]
        M["models<br/>Pieza, Digitalizacion, Tag"]
        E["exception<br/>ResourceNotFoundException, GlobalExceptionHandler"]
    end
    DB[("H2")]
    Cliente --> C
    C --> S
    S --> R
    S --> M
    R --> DB
    S -.->|lanza| E
    E -.->|responde 404| Cliente
```

| Capa         | Responsabilidad                                             | Clases                                                         |
| ------------ | ----------------------------------------------------------- | -------------------------------------------------------------- |
| controllers  | Reciben HTTP y delegan en el service, sin lógica de negocio | `PiezaController`, `DigitalizacionController`, `TagController` |
| services     | Orquestan: buscan entidades, aplican reglas y persisten     | `PiezaService`, `DigitalizacionService`, `TagService`          |
| repositories | Acceso a datos (Spring Data JPA)                            | `PiezaRepository`, `DigitalizacionRepository`, `TagRepository` |
| models       | Entidades JPA del dominio                                   | `Pieza`, `Digitalizacion`, `Tag`                               |
| exception    | Errores de "no encontrado" y su traducción a HTTP           | `ResourceNotFoundException`, `GlobalExceptionHandler`          |

## 3. Diagrama de base de datos

```mermaid
erDiagram
    PIEZA {
        bigint id PK
        varchar nombre
        varchar descripcion
        date fecha_alta
    }
    DIGITALIZACION {
        bigint id PK
        varchar url
        varchar descripcion
        bigint pieza_id FK
    }
    TAG {
        bigint id PK
        varchar nombre
    }
    DIGITALIZACION_TAGS {
        bigint digitalizacion_id FK
        bigint tags_id FK
    }
    PIEZA ||--o{ DIGITALIZACION : tiene
    DIGITALIZACION ||--o{ DIGITALIZACION_TAGS : tiene
    TAG ||--o{ DIGITALIZACION_TAGS : etiqueta
```

`DIGITALIZACION_TAGS` es la tabla intermedia que JPA genera para la relación
muchos a muchos entre digitalizaciones y tags.

## 4. Diagramas de secuencia

Cada participante indica entre corchetes la capa a la que pertenece.

### 4.1 Crear una digitalización de una pieza

```mermaid
sequenceDiagram
    actor Cliente
    participant C as DigitalizacionController<br/>[controller]
    participant S as DigitalizacionService<br/>[service]
    participant PR as PiezaRepository<br/>[repository]
    participant DR as DigitalizacionRepository<br/>[repository]
    participant H as GlobalExceptionHandler<br/>[exception]

    Cliente->>C: POST /piezas/{piezaId}/digitalizaciones
    C->>S: crear(piezaId, digitalizacion)
    S->>PR: findById(piezaId)
    alt la pieza no existe
        S-->>H: ResourceNotFoundException
        H-->>Cliente: 404 {"error": "Pieza no encontrada"}
    else la pieza existe
        S->>S: digitalizacion.setPieza(pieza)
        S->>DR: save(digitalizacion)
        DR-->>S: digitalizacion guardada
        S-->>C: digitalizacion
        C-->>Cliente: 200 digitalizacion
    end
```

### 4.2 Asociar un tag a una digitalización

```mermaid
sequenceDiagram
    actor Cliente
    participant C as DigitalizacionController<br/>[controller]
    participant S as DigitalizacionService<br/>[service]
    participant DR as DigitalizacionRepository<br/>[repository]
    participant TR as TagRepository<br/>[repository]
    participant D as Digitalizacion<br/>[model]

    Cliente->>C: POST /piezas/digitalizaciones/{digitalizacionId}/tags/{tagId}
    C->>S: agregarTag(digitalizacionId, tagId)
    S->>DR: findById(digitalizacionId)
    DR-->>S: digitalizacion
    S->>TR: findById(tagId)
    TR-->>S: tag
    S->>D: agregarTag(tag)
    S->>DR: save(digitalizacion)
    DR-->>S: digitalizacion guardada
    S-->>C: digitalizacion
    C-->>Cliente: 200 digitalizacion con el tag
```

Si la digitalización o el tag no existen, el service lanza
`ResourceNotFoundException` y `GlobalExceptionHandler` responde 404, igual que en 4.1.

### 4.3 Buscar piezas por tag

```mermaid
sequenceDiagram
    actor Cliente
    participant C as DigitalizacionController<br/>[controller]
    participant S as DigitalizacionService<br/>[service]
    participant DR as DigitalizacionRepository<br/>[repository]

    Cliente->>C: GET /piezas/buscarPiezasPorTag?tag=Historia
    C->>S: buscarPiezasPorTag("Historia")
    S->>DR: findByTagsNombre("Historia")
    DR-->>S: digitalizaciones con ese tag
    S->>S: obtiene la pieza de cada una, sin repetidos
    S-->>C: lista de piezas
    C-->>Cliente: 200 lista de piezas
```
