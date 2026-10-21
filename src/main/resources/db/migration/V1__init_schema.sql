-- ============================================================
-- SCHEMA: Aplicación tipo Uber (admin hub + app driver + app pasajero)
-- Motor: PostgreSQL 14+ con extensión PostGIS
-- ============================================================

CREATE EXTENSION IF NOT EXISTS postgis;

-- (Los enums viven como VARCHAR + CHECK: ver guia, Decisiones de diseño)

-- ============================================================
-- USUARIOS (PASAJEROS)
-- ============================================================

CREATE TABLE IF NOT EXISTS usuarios (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    id                          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nombre      VARCHAR(100) NOT NULL,
    poligono    geometry(Polygon, 4326) NOT NULL,
    activa      BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_zonas_poligono ON zonas_cobertura USING GIST(poligono);

-- ============================================================
-- TARIFAS
-- ============================================================

CREATE TABLE IF NOT EXISTS tarifas (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pasajero_id         UUID NOT NULL REFERENCES usuarios(id),
    conductor_id        UUID REFERENCES conductores(id),
    vehiculo_id         UUID REFERENCES vehiculos(id),
    zona_id             UUID REFERENCES zonas_cobertura(id),
    origen              geometry(Point, 4326) NOT NULL,
    destino             geometry(Point, 4326) NOT NULL,
    status              VARCHAR(20) NOT NULL DEFAULT 'requested'
        CHECK (status IN ('requested','accepted','arrived','in_progress','completed','cancelled','paid','disputed')),
    costo_total         DECIMAL(10,2),
    comision_app        DECIMAL(10,2),
    monto_conductor     DECIMAL(10,2),
    distancia_km        DECIMAL(10,2),
    motivo_cancelacion  TEXT,
    solicitado_at       TIMESTAMPTZ NOT NULL DEFAULT now(),
    aceptado_at         TIMESTAMPTZ,
    iniciado_at         TIMESTAMPTZ,
    finalizado_at       TIMESTAMPTZ,
    version             BIGINT NOT NULL DEFAULT 0
);

CREATE INDEX idx_viajes_pasajero ON viajes(pasajero_id);
CREATE INDEX idx_viajes_conductor ON viajes(conductor_id);
CREATE INDEX idx_viajes_status ON viajes(status);
CREATE INDEX idx_viajes_origen ON viajes USING GIST((origen::geography));

-- Un pasajero o conductor no debería tener más de un viaje activo a la vez.
-- También se valida en la aplicación; si la BD lo rechaza, Spring lanza DataIntegrityViolationException (→ 409).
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
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    viaje_id        UUID NOT NULL REFERENCES viajes(id) ON DELETE CASCADE,
    status_anterior VARCHAR(20)
        CHECK (status_anterior IN ('requested','accepted','arrived','in_progress','completed','cancelled','paid','disputed')),
    status_nuevo    VARCHAR(20) NOT NULL
        CHECK (status_nuevo IN ('requested','accepted','arrived','in_progress','completed','cancelled','paid','disputed')),
    actor_id        UUID,
    actor_tipo      VARCHAR(20) NOT NULL CHECK (actor_tipo IN ('pasajero','conductor','admin','sistema')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_history_viaje ON viaje_status_history(viaje_id);

-- ============================================================
-- CALIFICACIONES
-- ============================================================

CREATE TABLE IF NOT EXISTS calificaciones (
    id                              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conductor_id    UUID NOT NULL REFERENCES conductores(id),
    monto           DECIMAL(10,2) NOT NULL,
    referencia_mp   VARCHAR(255),
    status          VARCHAR(20) NOT NULL DEFAULT 'pendiente' CHECK (status IN ('pendiente','confirmado','fallido')),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    confirmado_at   TIMESTAMPTZ
);

CREATE INDEX idx_liquidaciones_conductor ON liquidaciones(conductor_id);
CREATE INDEX idx_liquidaciones_status ON liquidaciones(status);

-- ============================================================
-- MÉTODOS DE PAGO DEL CONDUCTOR (cuenta Mercado Pago)
-- ============================================================

CREATE TABLE IF NOT EXISTS metodos_pago_conductor (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conductor_id    UUID NOT NULL UNIQUE REFERENCES conductores(id) ON DELETE CASCADE,
    mp_account_id   VARCHAR(255) NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'activo',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- DOCUMENTOS DEL CONDUCTOR
-- ============================================================

CREATE TABLE IF NOT EXISTS documentos_conductor (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conductor_id        UUID NOT NULL REFERENCES conductores(id) ON DELETE CASCADE,
    tipo                VARCHAR(30) NOT NULL CHECK (tipo IN ('licencia','antecedentes','seguro','tarjeta_circulacion')),
    url                 TEXT NOT NULL,
    status_verificacion VARCHAR(20) NOT NULL DEFAULT 'pendiente' CHECK (status_verificacion IN ('pendiente','aprobado','rechazado')),
    revisado_por        UUID,
    created_at          TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_documentos_conductor ON documentos_conductor(conductor_id);

-- ============================================================
-- UBICACIÓN EN VIVO DEL CONDUCTOR (1 fila por conductor, se sobreescribe)
-- ============================================================

CREATE TABLE IF NOT EXISTS driver_locations (
    conductor_id    UUID PRIMARY KEY REFERENCES conductores(id) ON DELETE CASCADE,
    ubicacion       geometry(Point, 4326) NOT NULL,
    heading         SMALLINT,
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_driver_locations_ubicacion ON driver_locations USING GIST((ubicacion::geography));

-- ============================================================
-- ADMINS (admin hub)
-- ============================================================

CREATE TABLE IF NOT EXISTS admins (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    rol             VARCHAR(20) NOT NULL DEFAULT 'soporte' CHECK (rol IN ('soporte','finanzas','superadmin')),
    activo          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- ============================================================
-- DEVICE TOKENS (push notifications - FCM)
-- ============================================================

CREATE TABLE IF NOT EXISTS device_tokens (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    usuario_id      UUID REFERENCES usuarios(id) ON DELETE CASCADE,
    conductor_id    UUID REFERENCES conductores(id) ON DELETE CASCADE,
    token           TEXT NOT NULL,
    plataforma      VARCHAR(10) NOT NULL CHECK (plataforma IN ('ios','android')),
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
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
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
-- SELECT c.id, c.username, ST_Distance(dl.ubicacion::geography, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography) AS distancia_m
-- FROM conductores c
-- JOIN driver_locations dl ON dl.conductor_id = c.id
-- WHERE c.disponible = TRUE AND c.baneado = FALSE
--   AND ST_DWithin(dl.ubicacion::geography, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, 5000)
-- ORDER BY distancia_m ASC
-- LIMIT 5;