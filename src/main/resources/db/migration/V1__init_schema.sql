-- ============================================================
-- SCHEMA: Aplicación tipo Uber (admin hub + app driver + app pasajero)
-- Motor: PostgreSQL 14+ con extensión PostGIS
-- ============================================================

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS postgis;

-- ============================================================
-- ENUMS
-- ============================================================

CREATE TYPE viaje_status AS ENUM (
    'requested', 'accepted', 'arrived', 'in_progress',
    'completed', 'cancelled', 'paid', 'disputed'
);

CREATE TYPE actor_tipo AS ENUM ('pasajero', 'conductor', 'admin', 'sistema');

CREATE TYPE liquidacion_status AS ENUM ('pendiente', 'confirmado', 'fallido');

CREATE TYPE documento_tipo AS ENUM ('licencia', 'antecedentes', 'seguro', 'tarjeta_circulacion');

CREATE TYPE verificacion_status AS ENUM ('pendiente', 'aprobado', 'rechazado');

CREATE TYPE admin_rol AS ENUM ('soporte', 'finanzas', 'superadmin');

CREATE TYPE plataforma_tipo AS ENUM ('ios', 'android');

-- ============================================================
-- USUARIOS (PASAJEROS)
-- ============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username        VARCHAR(50) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    telefono        VARCHAR(20) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    imagen_url      TEXT,
    baneado         BOOLEAN NOT NULL DEFAULT FALSE,
    motivo_baneo    TEXT,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_usuarios_email ON usuarios(email);
CREATE INDEX idx_usuarios_telefono ON usuarios(telefono);

-- ============================================================
-- CONDUCTORES
-- ============================================================

CREATE TABLE IF NOT EXISTS conductores (
    id                          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    username                    VARCHAR(50) NOT NULL,
    email                       VARCHAR(255) NOT NULL UNIQUE,
    telefono                    VARCHAR(20) NOT NULL UNIQUE,
    password_hash               VARCHAR(255) NOT NULL,
    imagen_url                  TEXT,
    baneado                     BOOLEAN NOT NULL DEFAULT FALSE,
    motivo_baneo                TEXT,
    disponible                  BOOLEAN NOT NULL DEFAULT FALSE,
    saldo_pendiente             DECIMAL(10,2) NOT NULL DEFAULT 0,
    fecha_limite_liquidacion    TIMESTAMPTZ,
    created_at                  TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at                  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_conductores_email ON conductores(email);
CREATE INDEX idx_conductores_telefono ON conductores(telefono);
CREATE INDEX idx_conductores_disponible ON conductores(disponible) WHERE disponible = TRUE;

-- ============================================================
-- VEHICULOS
-- ============================================================

CREATE TABLE IF NOT EXISTS vehiculos (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conductor_id    UUID NOT NULL REFERENCES conductores(id) ON DELETE CASCADE,
    placa           VARCHAR(15) NOT NULL UNIQUE,
    marca           VARCHAR(50) NOT NULL,
    modelo          VARCHAR(50) NOT NULL,
    color           VARCHAR(30),
    anio            SMALLINT,
    foto_url        TEXT,
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_vehiculos_conductor ON vehiculos(conductor_id);

-- ============================================================
-- ZONAS DE COBERTURA
-- ============================================================

CREATE TABLE IF NOT EXISTS zonas_cobertura (
    id          UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    nombre      VARCHAR(100) NOT NULL,
    poligono    geography(Polygon, 4326) NOT NULL,
    activa      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_zonas_poligono ON zonas_cobertura USING GIST(poligono);

-- ============================================================
-- TARIFAS
-- ============================================================

CREATE TABLE IF NOT EXISTS tarifas (
    id                      UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    zona_id                 UUID NOT NULL REFERENCES zonas_cobertura(id) ON DELETE CASCADE,
    tarifa_base             DECIMAL(10,2) NOT NULL,
    precio_por_km           DECIMAL(10,2) NOT NULL,
    precio_por_minuto       DECIMAL(10,2) NOT NULL,
    multiplicador_surge     DECIMAL(4,2) NOT NULL DEFAULT 1.0,
    vigente_desde           TIMESTAMPTZ NOT NULL DEFAULT now(),
    vigente_hasta           TIMESTAMPTZ
);

CREATE INDEX idx_tarifas_zona ON tarifas(zona_id);

-- ============================================================
-- VIAJES
-- ============================================================

CREATE TABLE IF NOT EXISTS viajes (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    pasajero_id         UUID NOT NULL REFERENCES usuarios(id),
    conductor_id        UUID REFERENCES conductores(id),
    vehiculo_id         UUID REFERENCES vehiculos(id),
    zona_id             UUID REFERENCES zonas_cobertura(id),
    origen              geography(Point, 4326) NOT NULL,
    destino             geography(Point, 4326) NOT NULL,
    status              viaje_status NOT NULL DEFAULT 'requested',
    costo_total         DECIMAL(10,2),
    comision_app        DECIMAL(10,2),
    monto_conductor     DECIMAL(10,2),
    distancia_km        DECIMAL(10,2),
    motivo_cancelacion  TEXT,
    solicitado_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    aceptado_at         TIMESTAMPTZ,
    iniciado_at         TIMESTAMPTZ,
    finalizado_at       TIMESTAMPTZ
);

CREATE INDEX idx_viajes_pasajero ON viajes(pasajero_id);
CREATE INDEX idx_viajes_conductor ON viajes(conductor_id);
CREATE INDEX idx_viajes_status ON viajes(status);
CREATE INDEX idx_viajes_origen ON viajes USING GIST(origen);

-- Un pasajero o conductor no debería tener más de un viaje activo a la vez.
-- Se recomienda reforzar esto también a nivel de aplicación (Spring Boot).
CREATE UNIQUE INDEX idx_viaje_activo_pasajero
    ON viajes(pasajero_id)
    WHERE status NOT IN ('completed', 'cancelled', 'paid', 'disputed');

CREATE UNIQUE INDEX idx_viaje_activo_conductor
    ON viajes(conductor_id)
    WHERE status NOT IN ('completed', 'cancelled', 'paid', 'disputed');

-- ============================================================
-- HISTORIAL DE ESTADOS DEL VIAJE (auditoría)
-- ============================================================

CREATE TABLE IF NOT EXISTS viaje_status_history (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    viaje_id        UUID NOT NULL REFERENCES viajes(id) ON DELETE CASCADE,
    status_anterior viaje_status,
    status_nuevo    viaje_status NOT NULL,
    actor_id        UUID,
    actor_tipo      actor_tipo NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_history_viaje ON viaje_status_history(viaje_id);

-- ============================================================
-- CALIFICACIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS calificaciones (
    id                              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    viaje_id                        UUID NOT NULL UNIQUE REFERENCES viajes(id) ON DELETE CASCADE,
    rating_pasajero_a_conductor     SMALLINT CHECK (rating_pasajero_a_conductor BETWEEN 1 AND 5),
    comentario_pasajero             TEXT,
    rating_conductor_a_pasajero     SMALLINT CHECK (rating_conductor_a_pasajero BETWEEN 1 AND 5),
    comentario_conductor            TEXT,
    created_at                      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- LIQUIDACIONES (transferencias del conductor vía Mercado Pago)
-- ============================================================

CREATE TABLE IF NOT EXISTS liquidaciones (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conductor_id    UUID NOT NULL REFERENCES conductores(id),
    monto           DECIMAL(10,2) NOT NULL,
    referencia_mp   VARCHAR(255),
    status          liquidacion_status NOT NULL DEFAULT 'pendiente',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirmado_at   TIMESTAMPTZ
);

CREATE INDEX idx_liquidaciones_conductor ON liquidaciones(conductor_id);
CREATE INDEX idx_liquidaciones_status ON liquidaciones(status);

-- ============================================================
-- MÉTODOS DE PAGO DEL CONDUCTOR (cuenta Mercado Pago)
-- ============================================================

CREATE TABLE IF NOT EXISTS metodos_pago_conductor (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conductor_id    UUID NOT NULL UNIQUE REFERENCES conductores(id) ON DELETE CASCADE,
    mp_account_id   VARCHAR(255) NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'activo',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- DOCUMENTOS DEL CONDUCTOR
-- ============================================================

CREATE TABLE IF NOT EXISTS documentos_conductor (
    id                  UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    conductor_id        UUID NOT NULL REFERENCES conductores(id) ON DELETE CASCADE,
    tipo                documento_tipo NOT NULL,
    url                 TEXT NOT NULL,
    status_verificacion verificacion_status NOT NULL DEFAULT 'pendiente',
    revisado_por        UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_documentos_conductor ON documentos_conductor(conductor_id);

-- ============================================================
-- UBICACIÓN EN VIVO DEL CONDUCTOR (1 fila por conductor, se sobreescribe)
-- ============================================================

CREATE TABLE IF NOT EXISTS driver_locations (
    conductor_id    UUID PRIMARY KEY REFERENCES conductores(id) ON DELETE CASCADE,
    ubicacion       geography(Point, 4326) NOT NULL,
    heading         SMALLINT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_driver_locations_ubicacion ON driver_locations USING GIST(ubicacion);

-- ============================================================
-- ADMINS (admin hub)
-- ============================================================

CREATE TABLE IF NOT EXISTS admins (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol             admin_rol NOT NULL DEFAULT 'soporte',
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- DEVICE TOKENS (push notifications - FCM)
-- ============================================================

CREATE TABLE IF NOT EXISTS device_tokens (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id      UUID REFERENCES usuarios(id) ON DELETE CASCADE,
    conductor_id    UUID REFERENCES conductores(id) ON DELETE CASCADE,
    token           TEXT NOT NULL,
    plataforma      plataforma_tipo NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_device_owner CHECK (
        (usuario_id IS NOT NULL AND conductor_id IS NULL) OR
        (usuario_id IS NULL AND conductor_id IS NOT NULL)
    )
);

CREATE INDEX idx_device_tokens_usuario ON device_tokens(usuario_id);
CREATE INDEX idx_device_tokens_conductor ON device_tokens(conductor_id);

-- ============================================================
-- NOTIFICACIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS notificaciones (
    id              UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    usuario_id      UUID REFERENCES usuarios(id) ON DELETE CASCADE,
    conductor_id    UUID REFERENCES conductores(id) ON DELETE CASCADE,
    titulo          VARCHAR(150) NOT NULL,
    mensaje         TEXT NOT NULL,
    leido           BOOLEAN NOT NULL DEFAULT FALSE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT chk_notif_owner CHECK (
        (usuario_id IS NOT NULL AND conductor_id IS NULL) OR
        (usuario_id IS NULL AND conductor_id IS NOT NULL)
    )
);

CREATE INDEX idx_notificaciones_usuario ON notificaciones(usuario_id) WHERE leido = FALSE;
CREATE INDEX idx_notificaciones_conductor ON notificaciones(conductor_id) WHERE leido = FALSE;

-- ============================================================
-- EJEMPLO: query de matching (conductores disponibles cerca de un punto)
-- ============================================================
-- SELECT c.id, c.username, ST_Distance(dl.ubicacion, ST_MakePoint(:lng, :lat)::geography) AS distancia_m
-- FROM conductores c
-- JOIN driver_locations dl ON dl.conductor_id = c.id
-- WHERE c.disponible = TRUE AND c.baneado = FALSE
--   AND ST_DWithin(dl.ubicacion, ST_MakePoint(:lng, :lat)::geography, 5000)
-- ORDER BY distancia_m ASC
-- LIMIT 5;