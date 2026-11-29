# Los Rabiosos — Archivo Digital

TP Integrador de Diseño de Software (UNSAM).

| Integrante           | Usuario de GitHub |
| -------------------- | ----------------- |
| Josefina Aranzana    | josearanzana      |
| Nicolás Bedacarratz  | Nicobeda          |
| Gonzalo Bedacarratz  | Gonzabeda         |
| Gonzalo Ventrici     | gonzaloventrici   |

## Cómo levantar la aplicación

Requisito: Java 21.

```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

- La API queda en `http://localhost:8080`.
- Corre con el perfil `local`: H2 en memoria, que arranca con los datos de ejemplo de `src/main/resources/data.sql` (3 tags, 3 piezas).
- La consola de H2 está en `http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:mem:archivo`, usuario `sa`, sin contraseña).

### Bot de Telegram

1. Crear un bot con [@BotFather](https://t.me/BotFather) y copiar el token.
2. Levantar la app con el token en una variable de entorno:

```bash
TELEGRAM_BOT_TOKEN=<token> ./mvnw spring-boot:run              # macOS / Linux
$env:TELEGRAM_BOT_TOKEN="<token>"; ./mvnw spring-boot:run      # PowerShell
```

3. Escribirle `/ayuda` al bot.

Sin el token, la app funciona igual pero el bot no arranca.

## Tests

```bash
./mvnw test
```

## Documentación

- [`docs/api.md`](docs/api.md): especificación de la API web.
- [`docs/test.md`](docs/test.md): secuencia de uso para probar todo el sistema.
- [`docs/diagramas.md`](docs/diagramas.md): diagramas de clases, arquitectura, base de datos y secuencia.
- [`ARCHITECTURE.md`](ARCHITECTURE.md): dominio y arquitectura general.
- [`AGENTS.md`](AGENTS.md): convenciones de código.
