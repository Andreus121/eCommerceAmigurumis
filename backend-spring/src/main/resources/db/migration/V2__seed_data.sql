-- ============================================================
-- V2__seed_data.sql
-- Datos iniciales: box_presets y usuario administrador
-- ============================================================

-- -------------------------------------------------------
-- Box presets (dimensiones realistas para amigurumis)
-- -------------------------------------------------------
-- SMALL  : amigurumis pequeños  (~8-12 cm de alto) como llaveros o figuras mini
-- MEDIUM : amigurumis medianos  (~15-22 cm de alto) — el tamaño más común
-- LARGE  : amigurumis grandes   (~25-35 cm de alto) o combos de varios piezas
INSERT INTO box_presets (code, length_cm, width_cm, height_cm, estimated_weight_kg) VALUES
    ('SMALL',  18.00, 14.00, 10.00, 0.20),
    ('MEDIUM', 25.00, 20.00, 15.00, 0.40),
    ('LARGE',  35.00, 28.00, 22.00, 0.75);

-- -------------------------------------------------------
-- Usuario administrador inicial
-- password: Admin1234! (BCrypt $2a$12$...)
-- Generado con BCryptPasswordEncoder.encode("Admin1234!")
-- -------------------------------------------------------
INSERT INTO users (name, email, password_hash, role, phone)
VALUES (
    'Administrador RinconGurumi',
    'admin@rincongurumi.cl',
    '$2a$12$MQnL4z1DsyUTYcVYAyZ.BOe7i5kMvlRnvgWdxHKyBCMzBuBpUNr9.',
    'ADMIN',
    NULL
)
ON CONFLICT (email) DO NOTHING;
