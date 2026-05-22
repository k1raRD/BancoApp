-- ============================================================
-- BaseDatos.sql — Banco App
-- ============================================================

-- Extensión para UUID (opcional, por si se necesita en el futuro)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- ============================================================
-- Tablas
-- ============================================================

CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    cliente_id VARCHAR(50) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(20) NOT NULL,
    edad INTEGER NOT NULL CHECK (edad >= 0),
    identificacion VARCHAR(20) NOT NULL UNIQUE,
    direccion VARCHAR(200) NOT NULL,
    telefono VARCHAR(15) NOT NULL,
    contrasena VARCHAR(255) NOT NULL,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    creado_en TIMESTAMP,
    actualizado_en TIMESTAMP
);

CREATE TABLE IF NOT EXISTS cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(20) NOT NULL UNIQUE,
    tipo_cuenta VARCHAR(20) NOT NULL CHECK (tipo_cuenta IN ('AHORRO', 'CORRIENTE')),
    saldo_inicial NUMERIC(19, 2)  NOT NULL DEFAULT 0.00,
    saldo_disponible NUMERIC(19, 2) NOT NULL DEFAULT 0.00,
    estado BOOLEAN NOT NULL DEFAULT TRUE,
    cliente_id BIGINT NOT NULL,
    CONSTRAINT fk_cuenta_cliente FOREIGN KEY (cliente_id)
    REFERENCES clientes (id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS movimientos (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL DEFAULT NOW(),
    tipo_movimiento VARCHAR(20) NOT NULL CHECK (tipo_movimiento IN ('CREDITO', 'DEBITO')),
    valor NUMERIC(19, 2) NOT NULL,
    saldo NUMERIC(19, 2) NOT NULL,
    cuenta_id BIGINT NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (cuenta_id)
    REFERENCES cuentas (id) ON DELETE CASCADE
);

-- ============================================================
-- Índices para performance
-- ============================================================
CREATE INDEX IF NOT EXISTS idx_cuentas_cliente_id ON cuentas (cliente_id);

CREATE INDEX IF NOT EXISTS idx_movimientos_cuenta_id ON movimientos (cuenta_id);

CREATE INDEX IF NOT EXISTS idx_movimientos_fecha ON movimientos (fecha);

-- Índice compuesto para la consulta de cupo diario
CREATE INDEX IF NOT EXISTS idx_movimientos_cuenta_fecha ON movimientos (cuenta_id, fecha);

-- ============================================================
-- Datos de ejemplo del enunciado
-- ============================================================

-- Clientes (contraseñas en texto plano — Spring las encripta en runtime)
INSERT INTO clientes (cliente_id, nombre, genero, edad, identificacion, direccion, telefono, contrasena, estado)
VALUES
    ('jose123',      'Jose Lema',          'Masculino', 30, '1001', 'Otavalo sn y principal',  '098254785', '1234', TRUE),
    ('mariana456',   'Marianela Montalvo', 'Femenino',  28, '1002', 'Amazonas y NNUU',         '097548965', '5678', TRUE),
    ('juan789',      'Juan Osorio',        'Masculino', 35, '1003', '13 junio y Equinoccial',  '098874587', '1245', TRUE)
ON CONFLICT DO NOTHING;

-- Cuentas
INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id)
VALUES
    ('478758', 'AHORRO',    2000.00, 2000.00, TRUE, (SELECT id FROM clientes WHERE cliente_id = 'jose123')),
    ('225487', 'CORRIENTE', 100.00,  100.00,  TRUE, (SELECT id FROM clientes WHERE cliente_id = 'mariana456')),
    ('495878', 'AHORRO',    0.00,    0.00,    TRUE, (SELECT id FROM clientes WHERE cliente_id = 'juan789')),
    ('496825', 'AHORRO',    540.00,  540.00,  TRUE, (SELECT id FROM clientes WHERE cliente_id = 'mariana456'))
ON CONFLICT DO NOTHING;