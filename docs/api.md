# API

Base URL: `http://localhost:8080`. Los bodies y las respuestas son JSON. La API nunca expone entidades: recibe `*RequestDTO` y devuelve `*ResponseDTO`.

## Catalogación: tags

Los tags son un conjunto cerrado. Un administrador lo cambia en tiempo de ejecución con estos endpoints.

| Método | Ruta         | Body                 | Respuesta                                                      |
| ------ | ------------ | -------------------- | -------------------------------------------------------------- |
| GET    | `/tags`      | -                    | `200` lista de tags ordenada por nombre                        |
| POST   | `/tags`      | `{"name": "Prensa"}` | `201` `{"id", "name"}` · `409` si ya existe ese nombre         |
| PUT    | `/tags/{id}` | `{"name": "..."}`    | `200` tag renombrado · `404` · `409` si el nombre ya está usado |
| DELETE | `/tags/{id}` | -                    | `204` · `404` · `409` si alguna digitalización lo usa          |

Los nombres de tag no distinguen mayúsculas: "prensa" y "Prensa" son el mismo tag.

## Digitalización: piezas

| Método | Ruta           | Body                                | Respuesta                                    |
| ------ | -------------- | ----------------------------------- | -------------------------------------------- |
| POST   | `/pieces`      | `{"name": "...", "description": "..."}` | `201` pieza creada · `400` si falta `name` |
| GET    | `/pieces/{id}` | -                                   | `200` pieza con sus digitalizaciones · `404` |

La `creationDate` (fecha de alta) la asigna el sistema con la fecha del día.

```json
{
  "id": 1,
  "name": "Diario Clarin",
  "description": "Edicion del 17 de octubre de 1950",
  "creationDate": "2026-11-01",
  "digitizations": [
    {"id": 1, "pieceId": 1, "url": "https://...", "description": "Tapa",
     "tags": [{"id": 3, "name": "Historia"}, {"id": 1, "name": "Prensa"}]}
  ]
}
```

## Digitalización y catalogación: digitalizaciones

| Método | Ruta                                       | Body                                | Respuesta                                                 |
| ------ | ------------------------------------------ | ----------------------------------- | --------------------------------------------------------- |
| POST   | `/pieces/{pieceId}/digitizations`          | `{"url": "...", "description": "..."}` | `201` digitalización creada · `404` si no existe la pieza |
| POST   | `/digitizations/{id}/tags/{tagId}`         | -                                   | `200` digitalización con el tag · `404` · `409` si ya lo tenía |
| DELETE | `/digitizations/{id}/tags/{tagId}`         | -                                   | `200` digitalización sin el tag · `404` · `409` si no lo tenía |

## Disponibilización: búsqueda de piezas

`GET /pieces` busca **piezas** (no digitalizaciones), con todos los filtros opcionales y combinables (se aplican con AND). Sin filtros lista todas. Como va a haber muchas piezas, el filtro corre en la base y el resultado siempre viene paginado.

| Parámetro     | Ejemplo        | Descripción                                                     |
| ------------- | -------------- | --------------------------------------------------------------- |
| `name`        | `diario`       | El nombre contiene el texto (sin distinguir mayúsculas)         |
| `description` | `1950`         | La descripción contiene el texto (sin distinguir mayúsculas)    |
| `from`        | `2026-11-01`   | Fecha de alta mayor o igual (`aaaa-mm-dd`)                      |
| `to`          | `2026-11-30`   | Fecha de alta menor o igual (`aaaa-mm-dd`)                      |
| `tag`         | `prensa`       | Alguna digitalización de la pieza tiene ese tag                 |
| `page`        | `0`            | Número de página, desde 0 (por defecto 0)                       |
| `size`        | `10`           | Tamaño de página (por defecto 10, máximo 50)                    |

Ejemplo: `GET /pieces?tag=prensa&from=2026-11-01&page=0&size=5`

```json
{"content": [ /* piezas como en GET /pieces/{id} */ ], "page": 0, "size": 5, "totalElements": 2, "totalPages": 1}
```

Para una fecha exacta se usa el mismo valor en `from` y `to`.

## Errores

Todos los errores devuelven `{"error": "<mensaje>"}`.

| Status | Cuándo                                                                     |
| ------ | -------------------------------------------------------------------------- |
| 400    | Body inválido (campo obligatorio vacío, JSON mal formado) o fecha mal escrita |
| 404    | No existe la pieza, la digitalización o el tag                             |
| 409    | Se viola una regla de negocio (tag duplicado, tag en uso, tag ya asignado o no asignado) |
