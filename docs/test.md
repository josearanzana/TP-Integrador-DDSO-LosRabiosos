# Secuencia de prueba

Recorrida completa del sistema con PowerShell. La base es H2 en memoria, así que
cada vez que se reinicia la app arranca vacía y los ids empiezan en 1.

## 0. Levantar la app

```powershell
./mvnw spring-boot:run
```

Los pasos siguientes se corren en otra terminal.

## 1. Preparar variables

```powershell
$u = "http://localhost:8080"
$h = @{ "Content-Type" = "application/json" }
```

## 2. Crear un tag

```powershell
Invoke-RestMethod -Method Post -Uri "$u/tags" -Headers $h -Body '{"nombre":"Historia"}'
```

Resultado esperado: el tag con `id` 1.

## 3. Crear una pieza

```powershell
Invoke-RestMethod -Method Post -Uri "$u/piezas" -Headers $h -Body '{"nombre":"Diario La Nacion","descripcion":"Edicion 1950"}'
```

Resultado esperado: la pieza con `id` 1 y la fecha de alta de hoy.

Nota: PowerShell 5 no envía bien las tildes en el body. Por eso los ejemplos van sin tildes.

## 4. Crear una digitalización de la pieza

```powershell
Invoke-RestMethod -Method Post -Uri "$u/piezas/1/digitalizaciones" -Headers $h -Body '{"url":"https://archivo.com/foto.jpg","descripcion":"Portada"}'
```

Resultado esperado: la digitalización con `id` 1.

## 5. Asociar el tag a la digitalización

```powershell
Invoke-RestMethod -Method Post -Uri "$u/piezas/digitalizaciones/1/tags/1"
```

Resultado esperado: la digitalización con el tag `Historia` en su lista de tags.

## 6. Buscar piezas

```powershell
# por nombre
Invoke-RestMethod -Uri "$u/piezas/buscar?nombre=diario"
# por descripción
Invoke-RestMethod -Uri "$u/piezas/buscarPorDescripcion?descripcion=1950"
# por fecha de alta (hoy)
Invoke-RestMethod -Uri ("$u/piezas/buscarPorFecha?fecha=" + (Get-Date -Format "yyyy-MM-dd"))
# por tag
Invoke-RestMethod -Uri "$u/piezas/buscarPiezasPorTag?tag=Historia"
```

Resultado esperado: en las cuatro búsquedas aparece la pieza "Diario La Nacion".

## 7. Casos de error

```powershell
Invoke-RestMethod -Method Post -Uri "$u/piezas/999/digitalizaciones" -Headers $h -Body '{"url":"x","descripcion":"y"}'
```

Resultado esperado: error 404 con `{"error":"Pieza no encontrada"}`.
