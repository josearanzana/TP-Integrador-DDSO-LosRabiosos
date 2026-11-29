# Los Rabiosos

Integrantes: Josefina Aranzana, Nicolas Bedacarratz, Gonzalo Bedacarratz, Gonzalo Ventrici

nombre user_git
1 josearanzana
2 Nicobeda
3 Gonzabeda
4 gonzaloventrici

# Cómo levantar la aplicación

Requisitos: Java 21.

```bash
./mvnw spring-boot:run
```

La app queda en `http://localhost:8080`. La base es H2 en memoria, así que arranca
vacía en cada ejecución. La consola de la base está en `http://localhost:8080/h2-console`
(URL `jdbc:h2:mem:archivoDigital`, usuario `sa`, sin contraseña).

## Tests

```bash
./mvnw test
```

## Documentación

- [`docs/api.md`](docs/api.md): especificación de la API.
- [`docs/test.md`](docs/test.md): secuencia de uso para probar todo el sistema.
- [`docs/diagramas.md`](docs/diagramas.md): diagramas de clases, arquitectura, base de datos y secuencia.
- [`ARCHITECTURE.md`](ARCHITECTURE.md): descripción del dominio y la arquitectura.

## Cómo correr los tests

```bash
./mvnw test
```

## Cómo ejecutar la app en local

```bash
./mvnw spring-boot:run
```

Perfil `local` por defecto (H2 in-memory, consola en `http://localhost:8080/h2-console`).
