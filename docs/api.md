# API

Base URL: `http://localhost:8080`. Todos los bodies y respuestas son JSON.

## Tags (catalogación)

| Método | Ruta    | Body                     | Respuesta                  |
| ------ | ------- | ------------------------ | -------------------------- |
| POST   | `/tags` | `{"nombre": "Historia"}` | Tag creado: `id`, `nombre` |
| GET    | `/tags` | -                        | Lista de tags              |

## Piezas (digitalización: alta de la pieza)

| Método | Ruta      | Body                                      | Respuesta                                                |
| ------ | --------- | ----------------------------------------- | -------------------------------------------------------- |
| POST   | `/piezas` | `{"nombre": "...", "descripcion": "..."}` | Pieza creada: `id`, `nombre`, `descripcion`, `fechaAlta` |
| GET    | `/piezas` | -                                         | Lista de todas las piezas                                |

`fechaAlta` la asigna el sistema con la fecha del día. No se envía en el body.

## Digitalizaciones (digitalización: asociar recursos a la pieza)

| Método | Ruta                                 | Body                                   | Respuesta                                                          |
| ------ | ------------------------------------ | -------------------------------------- | ------------------------------------------------------------------ |
| POST   | `/piezas/{piezaId}/digitalizaciones` | `{"url": "...", "descripcion": "..."}` | Digitalización creada: `id`, `url`, `descripcion`, `pieza`, `tags` |
| GET    | `/piezas/digitalizaciones`           | -                                      | Lista de todas las digitalizaciones                                |

## Asociar tags (catalogación)

| Método | Ruta                                                       | Body | Respuesta                          |
| ------ | ---------------------------------------------------------- | ---- | ---------------------------------- |
| POST   | `/piezas/digitalizaciones/{digitalizacionId}/tags/{tagId}` | -    | Digitalización con el tag agregado |

El tag tiene que existir antes. Los tags no son libres: se eligen del conjunto creado con `POST /tags`.

## Búsquedas (disponibilización)

Las búsquedas de piezas devuelven una lista de piezas, no de digitalizaciones.

| Método | Ruta                              | Parámetro              | Descripción                                                           |
| ------ | --------------------------------- | ---------------------- | --------------------------------------------------------------------- |
| GET    | `/piezas/buscar`                  | `nombre`               | Piezas cuyo nombre contiene el texto (sin distinguir mayúsculas)      |
| GET    | `/piezas/buscarPorDescripcion`    | `descripcion`          | Piezas cuya descripción contiene el texto (sin distinguir mayúsculas) |
| GET    | `/piezas/buscarPorFecha`          | `fecha` (`yyyy-MM-dd`) | Piezas dadas de alta en esa fecha                                     |
| GET    | `/piezas/buscarPiezasPorTag`      | `tag`                  | Piezas que tienen alguna digitalización con ese tag (nombre exacto)   |
| GET    | `/piezas/digitalizaciones/buscar` | `tag`                  | Digitalizaciones con ese tag (nombre exacto)                          |

## Errores

| Situación                               | Status | Body                     |
| --------------------------------------- | ------ | ------------------------ |
| Pieza, tag o digitalización inexistente | 404    | `{"error": "<mensaje>"}` |

## Limitaciones conocidas

- Las búsquedas no están paginadas.
- Las búsquedas no se pueden combinar: cada filtro es un endpoint distinto.
- Una `fecha` con formato inválido devuelve 500 en lugar de 400.
- La respuesta de una pieza no incluye sus digitalizaciones.
