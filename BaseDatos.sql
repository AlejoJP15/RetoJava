-- =========================================================
-- BaseDatos.sql - Prueba tecnica API bancaria
-- Motor: PostgreSQL
-- Docker lo ejecuta automaticamente al crear el contenedor de la BD.
-- =========================================================

CREATE TABLE IF NOT EXISTS persona (
    persona_id      BIGSERIAL     PRIMARY KEY,
    nombre          VARCHAR(100)  NOT NULL,
    genero          VARCHAR(20),
    edad            INTEGER,
    identificacion  VARCHAR(20)   NOT NULL UNIQUE,
    direccion       VARCHAR(200),
    telefono        VARCHAR(20)
);

-- Cliente hereda de Persona (misma PK)
CREATE TABLE IF NOT EXISTS cliente (
    cliente_id   BIGINT        PRIMARY KEY REFERENCES persona (persona_id) ON DELETE CASCADE,
    contrasena   VARCHAR(100)  NOT NULL,
    estado       BOOLEAN       NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS cuenta (
    cuenta_id         BIGSERIAL      PRIMARY KEY,
    numero_cuenta     VARCHAR(20)    NOT NULL UNIQUE,
    tipo_cuenta       VARCHAR(20)    NOT NULL,
    saldo_inicial     NUMERIC(15,2)  NOT NULL,
    saldo_disponible  NUMERIC(15,2)  NOT NULL,
    estado            BOOLEAN        NOT NULL DEFAULT TRUE,
    cliente_id        BIGINT         NOT NULL REFERENCES cliente (cliente_id)
);

CREATE TABLE IF NOT EXISTS movimiento (
    movimiento_id    BIGSERIAL      PRIMARY KEY,
    fecha            TIMESTAMP      NOT NULL,
    tipo_movimiento  VARCHAR(20)    NOT NULL,
    valor            NUMERIC(15,2)  NOT NULL,
    saldo            NUMERIC(15,2)  NOT NULL,
    cuenta_id        BIGINT         NOT NULL REFERENCES cuenta (cuenta_id)
);

CREATE INDEX IF NOT EXISTS idx_cuenta_cliente    ON cuenta (cliente_id);
CREATE INDEX IF NOT EXISTS idx_movimiento_cuenta ON movimiento (cuenta_id, fecha);

-- Los datos de los casos de uso (clientes, cuentas y movimientos del enunciado)
-- se crean ejecutando la coleccion de Postman en orden, para probar la API de punta a punta.
