# Secuencia de prueba

Recorrida completa del sistema: crear un tag, crear una pieza, crear una digitalización, catalogarla con el tag y buscarla.

La app arranca con los datos de `data.sql` (tags 1 a 3, piezas 1 a 3, digitalizaciones 1 a 4), así que lo que se crea acá toma el id siguiente: tag 4, pieza 4 y digitalización 5. Cada reinicio vuelve a ese estado.

## 0. Levantar la app

```bash
./mvnw spring-boot:run
```

Los pasos siguientes se corren en otra terminal. Están en `curl` (macOS, Linux o Git Bash). Al final está la misma secuencia en PowerShell.

## 1. Ver los datos de ejemplo

```bash
curl -s localhost:8080/tags
curl -s "localhost:8080/pieces?size=5"
```

Esperado: 3 tags y una página con 3 piezas (`totalElements: 3`).

## 2. Crear un tag

```bash
curl -s -X POST localhost:8080/tags -H "Content-Type: application/json" -d '{"name":"Deportes"}'
```

Esperado: `201` con `{"id":4,"name":"Deportes"}`.

## 3. Crear una pieza

```bash
curl -s -X POST localhost:8080/pieces -H "Content-Type: application/json" \
  -d '{"name":"El Grafico","description":"Revista de 1986"}'
```

Esperado: `201` con la pieza `id` 4 y `creationDate` de hoy.

## 4. Crear una digitalización de la pieza

```bash
curl -s -X POST localhost:8080/pieces/4/digitizations -H "Content-Type: application/json" \
  -d '{"url":"https://archivo.example/grafico-1986.jpg","description":"Tapa"}'
```

Esperado: `201` con la digitalización `id` 5, `pieceId` 4 y `tags` vacío.

## 5. Catalogar la digitalización con el tag

```bash
curl -s -X POST localhost:8080/digitizations/5/tags/4
```

Esperado: la digitalización con `Deportes` en `tags`.

## 6. Buscar

```bash
curl -s "localhost:8080/pieces?tag=deportes"                    # por tag
curl -s "localhost:8080/pieces?name=grafico"                    # por nombre
curl -s "localhost:8080/pieces?description=1986"                # por descripcion
curl -s "localhost:8080/pieces?from=$(date +%F)&to=$(date +%F)" # dadas de alta hoy
curl -s "localhost:8080/pieces?tag=prensa&description=1950"     # filtros combinados (pieza 1 de ejemplo)
curl -s "localhost:8080/pieces?size=2&page=1"                   # paginado
```

Esperado: las cuatro primeras devuelven "El Grafico". La combinada devuelve "Diario Clarin". La última devuelve la página 2 de 2 (`totalElements: 4`).

## 7. Administrar tags en tiempo de ejecución

```bash
curl -s -X PUT localhost:8080/tags/4 -H "Content-Type: application/json" -d '{"name":"Deporte"}'  # 200, renombrado
curl -s -X DELETE localhost:8080/tags/4 -w "%{http_code}\n"     # 409: la digitalizacion 5 lo usa
curl -s -X DELETE localhost:8080/digitizations/5/tags/4         # se lo saca
curl -s -X DELETE localhost:8080/tags/4 -w "%{http_code}\n"     # 204: ahora si se borra
```

## 8. Casos de error

```bash
curl -s -X POST localhost:8080/pieces/999/digitizations -H "Content-Type: application/json" \
  -d '{"url":"https://x","description":"y"}'                     # 404 Piece 999 not found
curl -s -X POST localhost:8080/tags -H "Content-Type: application/json" -d '{"name":"prensa"}'  # 409 ya existe
curl -s -X POST localhost:8080/pieces -H "Content-Type: application/json" -d '{"name":""}'      # 400 name vacio
curl -s "localhost:8080/pieces?from=29-11-2026"                  # 400 fecha invalida
curl -s -X POST localhost:8080/digitizations/1/tags/1            # 409 ya tiene el tag
```

## 9. Bot de Telegram

Con la app levantada con `TELEGRAM_BOT_TOKEN` (ver README), escribirle al bot:

```
/tags
/tag prensa
/nombre grafico
/fecha 2026-11-15
```

Esperado: `/tag prensa` responde "Diario Clarin" y "Revista Caras y Caretas" con sus urls. `/fecha 2026-11-15` responde las dos piezas de ejemplo de ese día.

## Anexo: la misma secuencia en PowerShell

```powershell
$u = "http://localhost:8080"; $h = @{ "Content-Type" = "application/json" }
Invoke-RestMethod -Method Post -Uri "$u/tags" -Headers $h -Body '{"name":"Deportes"}'
Invoke-RestMethod -Method Post -Uri "$u/pieces" -Headers $h -Body '{"name":"El Grafico","description":"Revista de 1986"}'
Invoke-RestMethod -Method Post -Uri "$u/pieces/4/digitizations" -Headers $h -Body '{"url":"https://archivo.example/grafico-1986.jpg","description":"Tapa"}'
Invoke-RestMethod -Method Post -Uri "$u/digitizations/5/tags/4"
(Invoke-RestMethod -Uri "$u/pieces?tag=deportes").content
```

PowerShell 5 no manda bien las tildes en el body, por eso los ejemplos van sin tildes.
