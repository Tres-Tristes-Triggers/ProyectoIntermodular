-- =====================================================================
-- 04-datos-ficticios.sql  |  Datos de DESARROLLO inventados (issue "Datos ficticios")
-- NO se carga por defecto: solo en entornos de desarrollo y de pruebas.
-- Ejecutar despues de 01, 02 y 03, como propietario o superusuario (inserta
-- la cuenta de administrador, que pl_app no puede crear).
-- No es idempotente: falla si ya hay datos. "Hoy" en estos datos = 22-12-2026.
--
-- Ningun dato personal real: nombres, NIP y correos (dominio .test) inventados.
-- Contrasena de TODAS las cuentas de prueba (solo desarrollo, nunca en produccion):
--     Prueba2027!
-- guardada como hash BCrypt (coste 10). Cuentas para entrar:
--     agente  NIP 10003 (grupo 1)      oficial NIP 10001 (grupo 1)      suboficial NIP 10002
--     inspector NIP 90003 (Inspeccion A)  intendente 90002  jefatura 90001
--     agente con cambio de contrasena obligatorio: NIP 10042
--     administrador: nombre_usuario "admin"
-- Agentes: 10001-10007 grupo 1, 10008-10014 grupo 2 ... 10036-10042 grupo 6
-- (el 1.o de cada grupo es oficial y el 2.o suboficial).
--
-- CUADRANTE. 7x7 con el ciclo del dominio (horarios.md): semanas [Manana, libre, Tarde, libre,
-- Noche, libre] desplazado una semana por grupo, asi cada semana hay un grupo de manana, otro de
-- tarde, otro de noche y tres libres. Semanas desde el lunes 21-12-2026 (S0):
--   semana      S0 21-dic  S1 28-dic  S2 4-ene  S3 11-ene  S4 18-ene  S5 25-ene  S6 1-feb  S7 8-feb  S8 15-feb  S9 22-feb
--   manana      G1         G2         G3        G4         G5         G6         G1        G2        G3         G4
--   tarde       G5         G6         G1        G2         G3         G4         G5        G6        G1         G2
--   noche       G3         G4         G5        G6         G1         G2         G3        G4        G5         G6
-- Administracion en 5x2 (DEC-03, 67, 68): Jefatura manana (intendente) y Inspeccion A siempre de
-- manana; Inspeccion B alterna manana y tarde; "Personal de jefatura" (rango jefatura) sin patron.
-- Jornadas del 21-12-2026 al 28-02-2027. Todas las solicitudes caen en semanas en que trabaja su grupo.
--
-- CASOS PARA DESARROLLAR (fechas 2027 salvo que se diga):
--   G4 manana, 11-17 ene: 3 permisos que son derecho (11-14, 12-15 y 13) dejan el turno en 5 el 12 y en
--      4 el 13; una cobertura de un voluntario del grupo 5 lo devuelve a 5. Las vacaciones del 11 al 15
--      que pide 10024 se rechazan por quedar por debajo de 5.
--   G1 manana, 1-7 feb: vacaciones aprobadas del oficial 10001 y del agente 10003 -> justo 5.
--   Traslado: 10003 (grupo 1) trabaja en el grupo 3 del 4 al 10 ene.
--   Cambio de turno aprobado del 4 al 10 ene entre 10007 (grupo 1, tarde) y 10020 (grupo 3, manana).
-- =====================================================================
BEGIN;

CREATE TEMP TABLE ficticio_clave (h text NOT NULL) ON COMMIT DROP;
INSERT INTO ficticio_clave VALUES ('$2a$10$abEw2MhsbphvyoPXSqDDYeM6Dj.s49THqRFWfPYJLwWvQmQUm18s.');

-- ---------------- Mandos ----------------
INSERT INTO usuario (nip, nombre, apellidos, hash_contrasena, debe_cambiar_contrasena, rango, grupo_id, correo)
SELECT v.nip, v.nombre, v.apellidos, c.h, false, v.rango, g.id, v.correo
FROM ficticio_clave c,
     (VALUES
        ('90001', 'Rosa',   'Almenar Vidal',     'jefatura',   'Personal de jefatura', 'jefatura@ejemplo.test'),
        ('90002', 'Tomás',  'Bermejo Cerdá',     'intendente', 'Jefatura mañana',      'intendente@ejemplo.test'),
        ('90003', 'Carmen', 'Dolz Esteve',       'inspector',  'Inspección A',         'inspector.a1@ejemplo.test'),
        ('90004', 'Jordi',  'Escrig Fabra',      'inspector',  'Inspección A',         'inspector.a2@ejemplo.test'),
        ('90005', 'Silvia', 'Ferrandis Granell', 'inspector',  'Inspección B',         'inspector.b1@ejemplo.test'),
        ('90006', 'Víctor', 'Gimeno Honrubia',   'inspector',  'Inspección B',         'inspector.b2@ejemplo.test')
     ) AS v(nip, nombre, apellidos, rango, grupo, correo)
JOIN grupo g ON g.nombre = v.grupo;

-- ---------------- Agentes: 6 grupos de 7 (el 1.º es oficial y el 2.º suboficial) ----------------
INSERT INTO usuario (nip, nombre, apellidos, hash_contrasena, debe_cambiar_contrasena, rango,
                     funcion, funcion_grupo_id, grupo_id, avisar_sin_preaviso, correo)
SELECT v.nip, v.nombre, v.apellidos, c.h, v.cambia, 'agente',
       v.funcion, CASE WHEN v.funcion IS NULL THEN NULL ELSE g.id END, g.id, v.sin_pre, v.correo
FROM ficticio_clave c,
     (VALUES
        ('10001', 'Luis', 'Navarro Notario', 'Grupo 1', 'oficial', 'agente01@ejemplo.test', false, false),
        ('10002', 'Elena', 'Peris Domingo', 'Grupo 1', 'suboficial', 'agente02@ejemplo.test', false, false),
        ('10003', 'Pablo', 'Llopis Piquer', 'Grupo 1', NULL::text, NULL::text, false, false),
        ('10004', 'Irene', 'Mora Fabra', 'Grupo 1', NULL::text, NULL::text, false, false),
        ('10005', 'Raúl', 'Tormo Rovira', 'Grupo 1', NULL::text, NULL::text, true, false),
        ('10006', 'Nuria', 'Albert Honrubia', 'Grupo 1', NULL::text, NULL::text, false, false),
        ('10007', 'Sergio', 'Ferrer Tárrega', 'Grupo 1', NULL::text, NULL::text, false, false),
        ('10008', 'Clara', 'Gil Juan', 'Grupo 2', 'oficial', 'agente08@ejemplo.test', false, false),
        ('10009', 'Andrés', 'Roca Vilar', 'Grupo 2', 'suboficial', 'agente09@ejemplo.test', false, false),
        ('10010', 'Lucía', 'Beltrán Martí', 'Grupo 2', NULL::text, NULL::text, false, false),
        ('10011', 'Mario', 'Serrano Cerdá', 'Grupo 2', NULL::text, NULL::text, false, false),
        ('10012', 'Alba', 'Segarra Oliver', 'Grupo 2', NULL::text, NULL::text, false, false),
        ('10013', 'Hugo', 'Font Esteve', 'Grupo 2', NULL::text, NULL::text, false, false),
        ('10014', 'Paula', 'Soler Quiles', 'Grupo 2', NULL::text, NULL::text, false, false),
        ('10015', 'Iván', 'Marín Granell', 'Grupo 3', 'oficial', 'agente15@ejemplo.test', false, false),
        ('10016', 'Sara', 'Ortiz Safont', 'Grupo 3', 'suboficial', 'agente16@ejemplo.test', false, false),
        ('10017', 'Diego', 'Cano Izquierdo', 'Grupo 3', NULL::text, NULL::text, false, false),
        ('10018', 'Eva', 'Pons Usó', 'Grupo 3', NULL::text, NULL::text, false, false),
        ('10019', 'Rubén', 'Climent Lluch', 'Grupo 3', NULL::text, NULL::text, true, false),
        ('10020', 'Marta', 'Ferrer Granell', 'Grupo 3', NULL::text, NULL::text, false, false),
        ('10021', 'Luis', 'Gil Safont', 'Grupo 3', NULL::text, NULL::text, false, false),
        ('10022', 'Elena', 'Roca Izquierdo', 'Grupo 4', 'oficial', 'agente22@ejemplo.test', false, false),
        ('10023', 'Pablo', 'Beltrán Usó', 'Grupo 4', 'suboficial', 'agente23@ejemplo.test', false, false),
        ('10024', 'Irene', 'Serrano Lluch', 'Grupo 4', NULL::text, NULL::text, false, false),
        ('10025', 'Raúl', 'Segarra Bellver', 'Grupo 4', NULL::text, NULL::text, false, false),
        ('10026', 'Nuria', 'Font Notario', 'Grupo 4', NULL::text, NULL::text, false, false),
        ('10027', 'Sergio', 'Soler Domingo', 'Grupo 4', NULL::text, NULL::text, false, false),
        ('10028', 'Clara', 'Marín Piquer', 'Grupo 4', NULL::text, NULL::text, false, false),
        ('10029', 'Andrés', 'Ortiz Fabra', 'Grupo 5', 'oficial', 'agente29@ejemplo.test', false, false),
        ('10030', 'Lucía', 'Cano Rovira', 'Grupo 5', 'suboficial', 'agente30@ejemplo.test', false, false),
        ('10031', 'Mario', 'Pons Honrubia', 'Grupo 5', NULL::text, NULL::text, false, false),
        ('10032', 'Alba', 'Climent Tárrega', 'Grupo 5', NULL::text, NULL::text, false, false),
        ('10033', 'Hugo', 'Vidal Juan', 'Grupo 5', NULL::text, NULL::text, true, false),
        ('10034', 'Paula', 'Navarro Vilar', 'Grupo 5', NULL::text, NULL::text, false, false),
        ('10035', 'Iván', 'Peris Martí', 'Grupo 5', NULL::text, NULL::text, false, false),
        ('10036', 'Sara', 'Llopis Cerdá', 'Grupo 6', 'oficial', 'agente36@ejemplo.test', false, false),
        ('10037', 'Diego', 'Mora Oliver', 'Grupo 6', 'suboficial', 'agente37@ejemplo.test', false, false),
        ('10038', 'Eva', 'Tormo Esteve', 'Grupo 6', NULL::text, NULL::text, false, false),
        ('10039', 'Rubén', 'Albert Quiles', 'Grupo 6', NULL::text, NULL::text, false, false),
        ('10040', 'Marta', 'Soler Martí', 'Grupo 6', NULL::text, NULL::text, false, false),
        ('10041', 'Luis', 'Marín Cerdá', 'Grupo 6', NULL::text, NULL::text, false, false),
        ('10042', 'Elena', 'Ortiz Oliver', 'Grupo 6', NULL::text, NULL::text, false, true)
     ) AS v(nip, nombre, apellidos, grupo, funcion, correo, sin_pre, cambia)
JOIN grupo g ON g.nombre = v.grupo;

-- Cuenta tecnica de administrador (en produccion la crea quien despliega)
INSERT INTO administrador (nombre_usuario, hash_contrasena) SELECT 'admin', h FROM ficticio_clave;

-- Limite de vacaciones distinto de 22 dias (DEC-52)
INSERT INTO dias_vacaciones (usuario_id, anio, dias) VALUES
    ((SELECT id FROM usuario WHERE nip = '10003'), 2027, 26),
    ((SELECT id FROM usuario WHERE nip = '10015'), 2026, 24);

-- ---------------- Patrones y ciclos ----------------
-- Todos empiezan el lunes 21-12-2026. 7x7: ciclo de 6 semanas; 5x2: lunes a viernes.
INSERT INTO patron (grupo_id, fecha_inicio, dias_semana)
SELECT id, DATE '2026-12-21', CASE WHEN nombre LIKE 'Grupo %' THEN 7 ELSE 5 END
FROM grupo
WHERE nombre IN ('Grupo 1','Grupo 2','Grupo 3','Grupo 4','Grupo 5','Grupo 6',
                 'Inspección A','Inspección B','Jefatura mañana');

INSERT INTO patron_semana (patron_id, posicion, turno_id)
SELECT p.id, v.posicion, t.id
FROM (VALUES
        ('Grupo 1', 1, 'Mañana'),
        ('Grupo 1', 2, NULL),
        ('Grupo 1', 3, 'Tarde'),
        ('Grupo 1', 4, NULL),
        ('Grupo 1', 5, 'Noche'),
        ('Grupo 1', 6, NULL),
        ('Grupo 2', 1, NULL),
        ('Grupo 2', 2, 'Mañana'),
        ('Grupo 2', 3, NULL),
        ('Grupo 2', 4, 'Tarde'),
        ('Grupo 2', 5, NULL),
        ('Grupo 2', 6, 'Noche'),
        ('Grupo 3', 1, 'Noche'),
        ('Grupo 3', 2, NULL),
        ('Grupo 3', 3, 'Mañana'),
        ('Grupo 3', 4, NULL),
        ('Grupo 3', 5, 'Tarde'),
        ('Grupo 3', 6, NULL),
        ('Grupo 4', 1, NULL),
        ('Grupo 4', 2, 'Noche'),
        ('Grupo 4', 3, NULL),
        ('Grupo 4', 4, 'Mañana'),
        ('Grupo 4', 5, NULL),
        ('Grupo 4', 6, 'Tarde'),
        ('Grupo 5', 1, 'Tarde'),
        ('Grupo 5', 2, NULL),
        ('Grupo 5', 3, 'Noche'),
        ('Grupo 5', 4, NULL),
        ('Grupo 5', 5, 'Mañana'),
        ('Grupo 5', 6, NULL),
        ('Grupo 6', 1, NULL),
        ('Grupo 6', 2, 'Tarde'),
        ('Grupo 6', 3, NULL),
        ('Grupo 6', 4, 'Noche'),
        ('Grupo 6', 5, NULL),
        ('Grupo 6', 6, 'Mañana'),
        ('Inspección A', 1, 'Mañana'),
        ('Inspección B', 1, 'Mañana'),
        ('Inspección B', 2, 'Tarde'),
        ('Jefatura mañana', 1, 'Mañana')
     ) AS v(grupo, posicion, turno)
JOIN grupo g ON g.nombre = v.grupo
JOIN patron p ON p.grupo_id = g.id
LEFT JOIN turno t ON t.nombre = v.turno;

-- ---------------- Traslado temporal: 10003 (grupo 1, tarde) trabaja en el grupo 3 (manana) del 4 al 10 de enero ----------------
INSERT INTO traslado (usuario_id, grupo_id, fecha_inicio, fecha_fin, creado_por_id, creado_en)
VALUES ((SELECT id FROM usuario WHERE nip = '10003'), (SELECT id FROM grupo WHERE nombre = 'Grupo 3'), DATE '2027-01-04', DATE '2027-01-10', (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-21 09:00+00');

-- ---------------- Jornadas: 70 dias desde el patron (cuadrante) ----------------
-- Cada usuario activo trabaja segun el patron de su grupo del dia (el de destino si hay traslado).
INSERT INTO jornada (usuario_id, fecha, turno_id, grupo_id, traslado_id)
SELECT u.id, DATE '2026-12-21' + k, ps.turno_id, p.grupo_id, t.id
FROM usuario u
CROSS JOIN generate_series(0, 69) AS k
LEFT JOIN traslado t ON t.usuario_id = u.id AND DATE '2026-12-21' + k BETWEEN t.fecha_inicio AND t.fecha_fin
JOIN patron p ON p.grupo_id = COALESCE(t.grupo_id, u.grupo_id)
JOIN patron_semana ps ON ps.patron_id = p.id
 AND ps.posicion = (floor((DATE '2026-12-21' + k - p.fecha_inicio) / 7.0)::int
                    % (SELECT count(*) FROM patron_semana x WHERE x.patron_id = p.id)) + 1
WHERE u.activo AND ps.turno_id IS NOT NULL
  AND (p.dias_semana = 7 OR extract(isodow FROM DATE '2026-12-21' + k) <= 5);

UPDATE patron SET generado_hasta = DATE '2027-02-28';

-- ---------------- Cobertura: un voluntario del grupo 5 (libra esa semana) cubre la manana del grupo 4 el 13-ene ----------------
INSERT INTO jornada (usuario_id, fecha, turno_id, grupo_id, asignada_por_id, asignada_en)
VALUES ((SELECT id FROM usuario WHERE nip = '10030'), DATE '2027-01-13', (SELECT id FROM turno WHERE nombre = 'Mañana'), (SELECT id FROM grupo WHERE nombre = 'Grupo 4'), (SELECT id FROM usuario WHERE nip = '90005'), TIMESTAMPTZ '2026-12-22 08:00+00');

INSERT INTO voluntario (usuario_id, inscrito_en) VALUES
    ((SELECT id FROM usuario WHERE nip = '10010'), TIMESTAMPTZ '2026-12-01 10:00+00'),
    ((SELECT id FROM usuario WHERE nip = '10030'), TIMESTAMPTZ '2026-12-02 10:00+00'),
    ((SELECT id FROM usuario WHERE nip = '10040'), TIMESTAMPTZ '2026-12-03 10:00+00');
INSERT INTO rechazo_voluntario (usuario_id, fecha) VALUES ((SELECT id FROM usuario WHERE nip = '10010'), DATE '2026-12-12');

-- ---------------- Fichajes (hora de Madrid = UTC+1) ----------------
-- 21-12: grupo 1 de manana y grupo 5 de tarde, con entrada y salida
UPDATE jornada SET entrada_real = TIMESTAMPTZ '2026-12-21 04:48+00', salida_real = TIMESTAMPTZ '2026-12-21 13:12+00'
WHERE fecha = DATE '2026-12-21' AND usuario_id = (SELECT id FROM usuario WHERE nip = '10003');
UPDATE jornada SET entrada_real = TIMESTAMPTZ '2026-12-21 04:55+00', salida_real = TIMESTAMPTZ '2026-12-21 13:10+00'
WHERE fecha = DATE '2026-12-21' AND usuario_id = (SELECT id FROM usuario WHERE nip = '10004');
UPDATE jornada SET entrada_real = TIMESTAMPTZ '2026-12-21 12:47+00', salida_real = TIMESTAMPTZ '2026-12-21 21:14+00'
WHERE fecha = DATE '2026-12-21' AND usuario_id = (SELECT id FROM usuario WHERE nip = '10032');
-- 22-12 (hoy): un agente ha entrado y aun no ha salido
UPDATE jornada SET entrada_real = TIMESTAMPTZ '2026-12-22 04:51+00'
WHERE fecha = DATE '2026-12-22' AND usuario_id = (SELECT id FROM usuario WHERE nip = '10005');

-- ---------------- Solicitudes: un ejemplo de cada tipo y estado ----------------
-- Vacaciones aprobadas (primera revision del oficial y final del inspector) + su ausencia. Grupo 1 trabaja 1-7 feb (manana)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('vacaciones', NULL, (SELECT id FROM usuario WHERE nip = '10003'), NULL, DATE '2027-02-01', DATE '2027-02-07',
        NULL, TIMESTAMPTZ '2026-12-08 09:00+00', 'aprobada', NULL, NULL,
        (SELECT id FROM usuario WHERE nip = '10001'), TIMESTAMPTZ '2026-12-10 09:00+00', (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-11 09:00+00',
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10003'), DATE '2027-02-01', DATE '2027-02-07', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10003') AND tipo = 'vacaciones' AND fecha_inicio = DATE '2027-02-01'));

-- Vacaciones del OFICIAL del grupo 1 (no tiene primera revision: la salta, solicitudes.md) -> junto con 10003, el turno queda en 5
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('vacaciones', NULL, (SELECT id FROM usuario WHERE nip = '10001'), NULL, DATE '2027-02-01', DATE '2027-02-07',
        NULL, TIMESTAMPTZ '2026-12-09 09:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-14 09:00+00',
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10001'), DATE '2027-02-01', DATE '2027-02-07', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10001') AND tipo = 'vacaciones' AND fecha_inicio = DATE '2027-02-01'));

-- Vacaciones en primera revision (grupo 2 trabaja 25-31 ene), en revision final (grupo 3, 18-24 ene) y rechazadas
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('vacaciones', NULL, (SELECT id FROM usuario WHERE nip = '10010'), NULL, DATE '2027-01-25', DATE '2027-01-31',
        NULL, TIMESTAMPTZ '2026-12-20 09:00+00', 'primera_revision', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('vacaciones', NULL, (SELECT id FROM usuario WHERE nip = '10017'), NULL, DATE '2027-01-18', DATE '2027-01-24',
        NULL, TIMESTAMPTZ '2026-12-19 09:00+00', 'revision_final', NULL, NULL,
        (SELECT id FROM usuario WHERE nip = '10015'), TIMESTAMPTZ '2026-12-21 09:00+00', NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('vacaciones', NULL, (SELECT id FROM usuario WHERE nip = '10024'), NULL, DATE '2027-01-11', DATE '2027-01-15',
        NULL, TIMESTAMPTZ '2026-12-21 09:00+00', 'rechazada', NULL, NULL,
        (SELECT id FROM usuario WHERE nip = '10022'), TIMESTAMPTZ '2026-12-22 09:00+00', NULL, NULL,
        'El turno quedaría por debajo de 5 agentes', NULL, NULL);

-- Dia libre aprobado (con ausencia; grupo 1 trabaja el 5-ene) y dia libre cancelado por el propio agente (grupo 2 trabaja el 12-ene)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('dia_libre', NULL, (SELECT id FROM usuario WHERE nip = '10005'), NULL, DATE '2027-01-05', DATE '2027-01-05',
        NULL, TIMESTAMPTZ '2026-12-14 09:00+00', 'aprobada', NULL, NULL,
        (SELECT id FROM usuario WHERE nip = '10001'), TIMESTAMPTZ '2026-12-21 09:00+00', (SELECT id FROM usuario WHERE nip = '90004'), TIMESTAMPTZ '2026-12-21 12:00+00',
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10005'), DATE '2027-01-05', DATE '2027-01-05', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10005') AND tipo = 'dia_libre' AND fecha_inicio = DATE '2027-01-05'));

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('dia_libre', NULL, (SELECT id FROM usuario WHERE nip = '10012'), NULL, DATE '2027-01-12', DATE '2027-01-12',
        NULL, TIMESTAMPTZ '2026-12-18 09:00+00', 'cancelada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, (SELECT id FROM usuario WHERE nip = '10012'), TIMESTAMPTZ '2026-12-21 18:00+00');

-- Permisos que son un derecho (se aprueban solos, con ausencia): uno en el grupo 3 (18-24 ene) y tres en el grupo 4 (11-17 ene)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('permiso', (SELECT id FROM tipo_permiso WHERE nombre = 'Fallecimiento de un familiar'), (SELECT id FROM usuario WHERE nip = '10020'), NULL, DATE '2027-01-20', DATE '2027-01-23',
        NULL, TIMESTAMPTZ '2026-12-21 20:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10020'), DATE '2027-01-20', DATE '2027-01-23', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10020') AND tipo = 'permiso' AND fecha_inicio = DATE '2027-01-20'));

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('permiso', (SELECT id FROM tipo_permiso WHERE nombre = 'Fallecimiento de un familiar'), (SELECT id FROM usuario WHERE nip = '10026'), NULL, DATE '2027-01-11', DATE '2027-01-14',
        NULL, TIMESTAMPTZ '2026-12-20 09:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10026'), DATE '2027-01-11', DATE '2027-01-14', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10026') AND tipo = 'permiso' AND fecha_inicio = DATE '2027-01-11'));

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('permiso', (SELECT id FROM tipo_permiso WHERE nombre = 'Accidente o enfermedad grave de un familiar'), (SELECT id FROM usuario WHERE nip = '10028'), NULL, DATE '2027-01-12', DATE '2027-01-15',
        NULL, TIMESTAMPTZ '2026-12-20 11:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10028'), DATE '2027-01-12', DATE '2027-01-15', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10028') AND tipo = 'permiso' AND fecha_inicio = DATE '2027-01-12'));

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('permiso', (SELECT id FROM tipo_permiso WHERE nombre = 'Permiso médico y asistencial'), (SELECT id FROM usuario WHERE nip = '10027'), NULL, DATE '2027-01-13', DATE '2027-01-13',
        NULL, TIMESTAMPTZ '2026-12-21 08:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10027'), DATE '2027-01-13', DATE '2027-01-13', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10027') AND tipo = 'permiso' AND fecha_inicio = DATE '2027-01-13'));

-- Licencia (no es derecho) pendiente de revision (grupo 5 trabaja 15-21 feb)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('permiso', (SELECT id FROM tipo_permiso WHERE nombre = 'Licencia por estudios'), (SELECT id FROM usuario WHERE nip = '10033'), NULL, DATE '2027-02-15', DATE '2027-02-19',
        NULL, TIMESTAMPTZ '2026-12-20 12:00+00', 'primera_revision', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

-- Baja medica abierta (con justificante adjunto) y baja medica ya cerrada
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('baja_medica', NULL, (SELECT id FROM usuario WHERE nip = '10031'), NULL, DATE '2026-12-18', NULL,
        NULL, TIMESTAMPTZ '2026-12-18 10:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10031'), DATE '2026-12-18', NULL, (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10031') AND tipo = 'baja_medica' AND fecha_inicio = DATE '2026-12-18'));

INSERT INTO adjunto_solicitud (solicitud_id, nombre_archivo, tipo_mime, contenido)
VALUES ((SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10031') AND tipo = 'baja_medica' AND fecha_inicio = DATE '2026-12-18'), 'justificante.png', 'image/png',
        decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==', 'base64'));

INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('baja_medica', NULL, (SELECT id FROM usuario WHERE nip = '10038'), NULL, DATE '2026-12-01', DATE '2026-12-15',
        NULL, TIMESTAMPTZ '2026-12-01 10:00+00', 'aprobada', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

INSERT INTO ausencia (usuario_id, fecha_inicio, fecha_fin, solicitud_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10038'), DATE '2026-12-01', DATE '2026-12-15', (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10038') AND tipo = 'baja_medica' AND fecha_inicio = DATE '2026-12-01'));

-- Cambios de turno de una semana entre un agente del grupo 1 y otro del 3 (una semana de trabajo de los dos, turnos distintos).
-- Esperando al companero (18-24 ene: grupo 1 de noche, grupo 3 de tarde)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('cambio_turno', NULL, (SELECT id FROM usuario WHERE nip = '10004'), (SELECT id FROM usuario WHERE nip = '10018'), DATE '2027-01-18', DATE '2027-01-24',
        'Cita médica de un familiar', TIMESTAMPTZ '2026-12-21 10:00+00', 'espera_companero', NULL, NULL,
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

-- Aceptado por el companero, en primera revision (1-7 feb: grupo 1 de manana, grupo 3 de noche)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('cambio_turno', NULL, (SELECT id FROM usuario WHERE nip = '10006'), (SELECT id FROM usuario WHERE nip = '10019'), DATE '2027-02-01', DATE '2027-02-07',
        'Acto familiar', TIMESTAMPTZ '2026-12-18 10:00+00', 'primera_revision', true, TIMESTAMPTZ '2026-12-22 08:00+00',
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

-- Rechazado por el companero (18-24 ene)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('cambio_turno', NULL, (SELECT id FROM usuario WHERE nip = '10002'), (SELECT id FROM usuario WHERE nip = '10021'), DATE '2027-01-18', DATE '2027-01-24',
        'Examen de oposición', TIMESTAMPTZ '2026-12-17 10:00+00', 'rechazada', false, TIMESTAMPTZ '2026-12-18 08:00+00',
        NULL, NULL, NULL, NULL,
        NULL, NULL, NULL);

-- Aprobado (4-10 ene: grupo 1 de tarde, grupo 3 de manana): efecto en sustitucion, una fila por jornada cedida
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('cambio_turno', NULL, (SELECT id FROM usuario WHERE nip = '10007'), (SELECT id FROM usuario WHERE nip = '10020'), DATE '2027-01-04', DATE '2027-01-10',
        'Cuidado de un familiar', TIMESTAMPTZ '2026-12-10 10:00+00', 'aprobada', true, TIMESTAMPTZ '2026-12-11 08:00+00',
        (SELECT id FROM usuario WHERE nip = '10001'), TIMESTAMPTZ '2026-12-21 09:00+00', (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-21 10:00+00',
        NULL, NULL, NULL);

INSERT INTO sustitucion (jornada_id, sustituto_id, solicitud_id)
SELECT j.id, CASE WHEN j.usuario_id = (SELECT id FROM usuario WHERE nip = '10007') THEN (SELECT id FROM usuario WHERE nip = '10020') ELSE (SELECT id FROM usuario WHERE nip = '10007') END,
       (SELECT id FROM solicitud WHERE solicitante_id = (SELECT id FROM usuario WHERE nip = '10007') AND tipo = 'cambio_turno' AND fecha_inicio = DATE '2027-01-04')
FROM jornada j
WHERE j.usuario_id IN ((SELECT id FROM usuario WHERE nip = '10007'), (SELECT id FROM usuario WHERE nip = '10020'))
  AND j.fecha BETWEEN DATE '2027-01-04' AND DATE '2027-01-10';

-- Del OFICIAL 10001 (no tiene primera revision) con 10029; aprobado y despues anulado por el inspector, sin efectos (15-21 feb: grupo 1 de tarde, grupo 5 de noche)
INSERT INTO solicitud (tipo, tipo_permiso_id, solicitante_id, companero_id, fecha_inicio, fecha_fin,
                       justificacion, creada_en, estado, companero_acepta, companero_respondio_en,
                       primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
                       motivo_rechazo, cerrada_por_id, cerrada_en)
VALUES ('cambio_turno', NULL, (SELECT id FROM usuario WHERE nip = '10001'), (SELECT id FROM usuario WHERE nip = '10029'), DATE '2027-02-15', DATE '2027-02-21',
        'Asunto personal', TIMESTAMPTZ '2026-12-10 10:00+00', 'anulada', true, TIMESTAMPTZ '2026-12-11 08:00+00',
        NULL, NULL, (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-21 12:00+00',
        NULL, (SELECT id FROM usuario WHERE nip = '90003'), TIMESTAMPTZ '2026-12-22 08:30+00');

-- ---------------- Etiquetas y publicaciones (bandejas) ----------------
INSERT INTO etiqueta (nombre) VALUES ('Servicio'), ('Formación'), ('Avisos');

-- Para todos (sin grupos destinatarios)
INSERT INTO publicacion (autor_id, titulo, texto, publicada_en, etiqueta_id)
VALUES ((SELECT id FROM usuario WHERE nip = '90003'), 'Calendario de formación de enero',
        'Se publica el calendario de jornadas de formación obligatoria de enero.',
        TIMESTAMPTZ '2026-12-20 09:00+00', (SELECT id FROM etiqueta WHERE nombre = 'Formación'));

-- Solo para los grupos 1 y 2, con datos extra y una imagen adjunta
INSERT INTO publicacion (autor_id, titulo, texto, publicada_en, datos, etiqueta_id)
VALUES ((SELECT id FROM usuario WHERE nip = '10001'), 'Cambio de vehículo patrulla',
        'A partir del lunes el vehículo asignado a vuestros grupos es el patrulla 3.',
        TIMESTAMPTZ '2026-12-21 08:30+00', '{"lugar": "Parking norte"}'::jsonb,
        (SELECT id FROM etiqueta WHERE nombre = 'Servicio'));
INSERT INTO publicacion_grupo (publicacion_id, grupo_id)
SELECT p.id, g.id FROM publicacion p, grupo g
WHERE p.titulo = 'Cambio de vehículo patrulla' AND g.nombre IN ('Grupo 1', 'Grupo 2');
INSERT INTO adjunto (publicacion_id, nombre_archivo, tipo_mime, contenido)
SELECT id, 'plano-parking.png', 'image/png',
       decode('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg==', 'base64')
FROM publicacion WHERE titulo = 'Cambio de vehículo patrulla';

COMMIT;
