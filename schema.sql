
-- HotelNova - Schema PostgreSQL (Supabase)

-- ── TIPOS ENUM ────────────────────────────────────────────────
-- PostgreSQL usa tipos ENUM nativos
DROP TYPE IF EXISTS estado_habitacion CASCADE;
DROP TYPE IF EXISTS tipo_habitacion   CASCADE;
DROP TYPE IF EXISTS rol_usuario       CASCADE;
DROP TYPE IF EXISTS estado_reserva    CASCADE;

CREATE TYPE estado_habitacion AS ENUM ('DISPONIBLE', 'OCUPADA');
CREATE TYPE tipo_habitacion   AS ENUM ('SIMPLE', 'DOBLE', 'SUITE', 'FAMILIAR');
CREATE TYPE rol_usuario        AS ENUM ('ADMIN', 'RECEPCIONISTA');
CREATE TYPE estado_reserva     AS ENUM ('ACTIVA', 'FINALIZADA', 'CANCELADA');

-- ── HABITACIONES ──────────────────────────────────────────────
CREATE TABLE habitaciones (
    id               BIGSERIAL PRIMARY KEY,
    numero           VARCHAR(10)        NOT NULL UNIQUE,
    tipo             tipo_habitacion    NOT NULL,
    capacidad        INTEGER            NOT NULL CHECK (capacidad > 0),
    precio_por_noche NUMERIC(10, 2)     NOT NULL CHECK (precio_por_noche >= 0),
    estado           estado_habitacion  NOT NULL DEFAULT 'DISPONIBLE',
    is_activa        BOOLEAN            NOT NULL DEFAULT TRUE,
    created_at       TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ── HUÉSPEDES ─────────────────────────────────────────────────
CREATE TABLE huespedes (
    id         BIGSERIAL PRIMARY KEY,
    nombre     VARCHAR(100) NOT NULL,
    apellido   VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    telefono   VARCHAR(20),
    documento  VARCHAR(30)  NOT NULL UNIQUE,
    is_activo  BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ── USUARIOS ──────────────────────────────────────────────────
CREATE TABLE usuarios (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    rol           rol_usuario  NOT NULL,
    is_activo     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

-- ── RESERVAS ──────────────────────────────────────────────────
CREATE TABLE reservas (
    id             BIGSERIAL PRIMARY KEY,
    habitacion_id  BIGINT          NOT NULL REFERENCES habitaciones(id),
    huesped_id     BIGINT          NOT NULL REFERENCES huespedes(id),
    fecha_checkin  DATE            NOT NULL,
    fecha_checkout DATE            NOT NULL,
    estado         estado_reserva  NOT NULL DEFAULT 'ACTIVA',
    costo_total    NUMERIC(10, 2),
    created_at     TIMESTAMP WITH TIME ZONE DEFAULT NOW(),

    -- Garantiza que checkin < checkout a nivel de BD
    CONSTRAINT chk_fechas CHECK (fecha_checkin < fecha_checkout)
);

-- ── ÍNDICES para mejorar consultas frecuentes ──────────────────
CREATE INDEX idx_habitaciones_estado  ON habitaciones(estado);
CREATE INDEX idx_habitaciones_tipo    ON habitaciones(tipo);
CREATE INDEX idx_reservas_habitacion  ON reservas(habitacion_id);
CREATE INDEX idx_reservas_huesped     ON reservas(huesped_id);
CREATE INDEX idx_reservas_estado      ON reservas(estado);
CREATE INDEX idx_reservas_fechas      ON reservas(fecha_checkin, fecha_checkout);

-- ── DATOS INICIALES ───────────────────────────────────────────
-- Usuario admin por defecto (password: admin123 con BCrypt)
INSERT INTO usuarios (username, password_hash, rol)
VALUES (
    'admin',
    '$2a$12$LQv3c1yqBWVHxkd0LHAkCOYz6TtxMQJqhN8/LewdBbZANDi5LQhHi',
    'ADMIN'
);

-- Habitaciones de ejemplo
INSERT INTO habitaciones (numero, tipo, capacidad, precio_por_noche)
VALUES
    ('101', 'SIMPLE',   1, 80000.00),
    ('102', 'SIMPLE',   1, 80000.00),
    ('201', 'DOBLE',    2, 160000.00),
    ('202', 'DOBLE',    2, 160000.00),
    ('301', 'SUITE',    3, 300000.00),
    ('401', 'FAMILIAR', 4, 250000.00);

-- Huésped de ejemplo
INSERT INTO huespedes (nombre, apellido, email, telefono, documento)
VALUES ('Stiven', 'Moscoso', 'stiven.moscoso@email.com', '3001234567', '12345678');