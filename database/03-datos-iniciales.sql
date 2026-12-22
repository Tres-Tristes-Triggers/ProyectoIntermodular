-- =====================================================================
-- 03-datos-iniciales.sql  |  Datos de instalacion (sin cuentas de usuario ni de administrador)
-- Ejecutar despues de 01 y 02, como propietario o superusuario.
-- =====================================================================
BEGIN;

-- Tipos de permiso (DP-021; convenio art. 8 y 9)
INSERT INTO tipo_permiso (nombre, es_derecho) VALUES
    ('Fallecimiento de un familiar', true),
    ('Accidente o enfermedad grave de un familiar', true),
    ('Matrimonio o unión de hecho (15 días)', true),
    ('Permiso médico y asistencial', true),
    ('Maternidad (16 semanas)', true),
    ('Paternidad', true),
    ('Licencia por interés particular', false),
    ('Licencia por estudios', false),
    ('Licencia por enfermedad de familiares', false),
    ('Licencia para el perfeccionamiento profesional', false),
    ('Licencia por cursos externos', false);

-- Grupos
INSERT INTO grupo (nombre, es_administracion) VALUES
    ('Jefatura mañana', true),
    ('Inspección A', true),
    ('Inspección B', true),
    ('Personal de jefatura', true),
    ('Grupo 1', false),
    ('Grupo 2', false),
    ('Grupo 3', false),
    ('Grupo 4', false),
    ('Grupo 5', false),
    ('Grupo 6', false);

-- Turnos del convenio
INSERT INTO turno (nombre, hora_inicio, hora_fin) VALUES
    ('Mañana', '05:50', '14:10'),
    ('Tarde',  '13:50', '22:10'),
    ('Noche',  '21:50', '06:10');

COMMIT;
