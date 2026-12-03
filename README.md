# Banco API - Prueba Técnica (perfil Junior)

API REST en **Java 17 + Spring Boot 3 + JPA + PostgreSQL**, desplegada con **Docker**.

Funcionalidades:
- **F1** – CRUD de `/clientes`, `/cuentas`, `/movimientos` (GET, POST, PUT, PATCH, DELETE)
- **F2** – Registro de movimientos: valores positivos/negativos, actualiza el saldo disponible y guarda el historial
- **F3** – Si no hay saldo, responde **400** con el mensaje `"Saldo no disponible"`
- **F4** (extra) – Reporte `/reportes?clienteId=2&fecha=2022-02-01,2022-02-28`
- **F5** (extra) – Prueba unitaria de la entidad `Cliente`

## Arquitectura (por capas)

```
controller  -> recibe HTTP, valida entrada (@Valid)
service     -> lógica de negocio (interfaces + impl)
repository  -> acceso a datos (patrón Repository con Spring Data JPA)
entity      -> entidades JPA: Persona <- Cliente (herencia JOINED), Cuenta, Movimiento
dto         -> objetos de entrada/salida (no se exponen las entidades ni la contraseña)
exception   -> excepciones propias + GlobalExceptionHandler (@RestControllerAdvice)
```

## Cómo ejecutarlo con Docker (recomendado)

Requisito: Docker Desktop abierto.

```bash
docker compose up --build
```

- La API queda en `http://localhost:8080/api`
- PostgreSQL en `localhost:5432` (usuario `postgres`, clave `postgres`, BD `banco`)
- `BaseDatos.sql` se ejecuta automáticamente al crear la BD.

Para empezar desde cero (borrar datos): `docker compose down -v`

## Cómo ejecutarlo sin Docker (desde el IDE)

1. Tener PostgreSQL corriendo con una BD llamada `banco` (o solo la BD con `docker compose up db`).
2. Abrir el proyecto en IntelliJ IDEA y ejecutar `BancoApiApplication`.

## Pruebas

```bash
mvn test
```

- `ClienteTest` – prueba unitaria de la entidad Cliente (F5)
- `ClienteControllerTest` – endpoint `/clientes` (201, 400 por validación, 404)
- `MovimientoControllerTest` – endpoint `/movimientos` (201 y "Saldo no disponible")
- `MovimientoServiceImplTest` – lógica de saldo con Mockito

## Postman

Importar `postman/Banco_API.postman_collection.json` y ejecutar las carpetas en orden (1 → 6).
Reproduce los casos de uso del enunciado.

## Ejemplos

Crear movimiento:
```json
POST /api/movimientos
{ "numeroCuenta": "478758", "tipoMovimiento": "Retiro", "valor": 575 }
```

Error de saldo:
```json
{
  "timestamp": "2026-12-03T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "mensaje": "Saldo no disponible",
  "path": "/api/movimientos",
  "detalles": []
}
```

Reporte:
```json
GET /api/reportes?clienteId=2&fecha=2022-02-01,2022-02-28
[
  { "Fecha": "8/2/2022", "Cliente": "Marianela Montalvo", "Numero Cuenta": "496825", "Tipo": "Ahorros",
    "Saldo Inicial": 540.00, "Estado": true, "Movimiento": -540.00, "Saldo Disponible": 0.00 },
  { "Fecha": "10/2/2022", "Cliente": "Marianela Montalvo", "Numero Cuenta": "225487", "Tipo": "Corriente",
    "Saldo Inicial": 100.00, "Estado": true, "Movimiento": 600.00, "Saldo Disponible": 700.00 }
]
```

## Decisiones de diseño (para la entrevista)

- **Retiro / Depósito**: el usuario puede enviar el valor con o sin signo; un `Retiro` siempre se guarda negativo y un `Deposito` positivo.
- **Saldo**: la cuenta guarda `saldoInicial` (no cambia) y `saldoDisponible` (cambia con cada movimiento). Cada movimiento guarda el saldo resultante, así queda el historial.
- **Eliminar/editar un movimiento** revierte su efecto en el saldo (y valida que no quede negativo).
- **No se elimina** un cliente con cuentas ni una cuenta con movimientos: se recomienda desactivarlos (`estado=false`) para no perder historial.
- **Errores**: todos tienen el mismo formato JSON gracias a `GlobalExceptionHandler`.
- **@Transactional** en los servicios: si algo falla al registrar un movimiento, no queda el saldo a medias.
