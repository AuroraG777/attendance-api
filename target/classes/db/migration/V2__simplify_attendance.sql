-- ─────────────────────────────────────────────────────────────
-- V2: Simplificar attendance para marcación por nombre libre
--
-- Cambios:
--   1. user_id pasa a ser nullable (empleadas no necesitan cuenta)
--   2. Se agrega employee_name para guardar el nombre libre
--   3. latitude y longitude pasan a ser nullable (GPS opcional)
-- ─────────────────────────────────────────────────────────────

-- user_id ya no es obligatorio (marcación anónima por nombre)
ALTER TABLE attendance ALTER COLUMN user_id DROP NOT NULL;

-- Nombre del empleado escrito libremente en el formulario
ALTER TABLE attendance ADD COLUMN employee_name VARCHAR(100);

-- GPS opcional: si el dispositivo no tiene GPS, igual puede marcar
ALTER TABLE attendance ALTER COLUMN latitude  DROP NOT NULL;
ALTER TABLE attendance ALTER COLUMN longitude DROP NOT NULL;
