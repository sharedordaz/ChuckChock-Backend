sql

-- ============================================================
-- V2__seed_admin.sql
-- Datos mínimos para arrancar la aplicación (admin + zona base)
-- ============================================================

-- ------------------------------------------------------------
-- ADMIN INICIAL
-- ------------------------------------------------------------
-- Password: Admin123! (BCrypt hash, cost 10)
-- ⚠️ Cámbialo en producción. Genera el hash con:
--    new BCryptPasswordEncoder().encode("TuPassword")
INSERT INTO admins (id, email, password_hash, rol, activo)
VALUES (
    uuid_generate_v4(),
    'admin@tudominio.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    'superadmin',
    TRUE
)
ON CONFLICT (email) DO NOTHING;