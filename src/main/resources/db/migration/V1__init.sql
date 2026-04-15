-- ─────────────────────────────────────────────────────────────
-- V1: Esquema inicial de la app de asistencia
-- Flyway ejecuta este archivo automáticamente al arrancar la app
-- ─────────────────────────────────────────────────────────────

-- Extensión para generar UUIDs en PostgreSQL
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ──────────────────────────────────────────
-- Tabla: users
-- ──────────────────────────────────────────
CREATE TABLE users (
    id            UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    username      VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,

    -- EMPLOYEE puede marcar asistencia
    -- ADMIN puede ver reportes y gestionar empleados
    role          VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE'
                  CHECK (role IN ('EMPLOYEE', 'ADMIN')),

    active        BOOLEAN     NOT NULL DEFAULT true,
    created_at    TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- ──────────────────────────────────────────
-- Tabla: attendance
-- Un registro por cada marcación (entrada o salida)
-- ──────────────────────────────────────────
CREATE TABLE attendance (
    id          UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id     UUID         NOT NULL REFERENCES users(id) ON DELETE RESTRICT,

    -- CHECK_IN = entrada, CHECK_OUT = salida
    type        VARCHAR(20)  NOT NULL
                CHECK (type IN ('CHECK_IN', 'CHECK_OUT')),

    recorded_at TIMESTAMP    NOT NULL DEFAULT NOW(),

    -- Coordenadas GPS capturadas en el momento de la marcación
    latitude    DECIMAL(9,6) NOT NULL,
    longitude   DECIMAL(9,6) NOT NULL,

    -- Token QR que se usó para marcar (para auditoría)
    qr_token    VARCHAR(20)  NOT NULL,

    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ──────────────────────────────────────────
-- Tabla: app_config
-- Configuración del sistema editable sin redesplegar
-- ──────────────────────────────────────────
CREATE TABLE app_config (
    key         VARCHAR(50)  PRIMARY KEY,
    value       VARCHAR(255) NOT NULL,
    description VARCHAR(255)
);

-- ──────────────────────────────────────────
-- Índices de rendimiento
-- ──────────────────────────────────────────
CREATE INDEX idx_attendance_user_id    ON attendance(user_id);
CREATE INDEX idx_attendance_recorded   ON attendance(recorded_at);
CREATE INDEX idx_attendance_user_date  ON attendance(user_id, recorded_at);

-- ──────────────────────────────────────────
-- Datos iniciales de configuración
-- Coordenadas: Plaza de Armas, Santiago (cámbiala por la del local)
-- ──────────────────────────────────────────
INSERT INTO app_config (key, value, description) VALUES
    ('location_lat',      '-33.437208',  'Latitud del local'),
    ('location_lng',      '-70.650450',  'Longitud del local'),
    ('allowed_radius_m',  '100',         'Radio permitido en metros'),
    ('shift_start_hour',  '8',           'Hora de inicio del turno (24h)'),
    ('shift_start_minute','0',           'Minuto de inicio del turno');

-- NOTA: Los usuarios de prueba se crean automáticamente en
-- DataInitializer.java al arrancar la app por primera vez.
-- Contraseñas: admin → admin123 | empleados → empleado123
