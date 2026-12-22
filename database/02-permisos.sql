-- =====================================================================
-- 02-permisos.sql  |  Roles y permisos (DP-015)
-- Ejecutar DESPUES de 01-esquema.sql, como superusuario o un rol con CREATEROLE.
-- pl_app se crea SIN contrasena: la fija quien despliegue
--   (ALTER ROLE pl_app PASSWORD '...'; fuera del repositorio).
-- =====================================================================
BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pl_propietario') THEN
        CREATE ROLE pl_propietario NOLOGIN;
    END IF;
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pl_app') THEN
        CREATE ROLE pl_app LOGIN;
    END IF;
END
$$;

-- pl_propietario es dueno de todos los objetos (tambien de las secuencias de identidad,
-- que cambian de dueno con su tabla).
DO $$
DECLARE t text;
BEGIN
    FOR t IN SELECT tablename FROM pg_tables WHERE schemaname = 'public' LOOP
        EXECUTE format('ALTER TABLE public.%I OWNER TO pl_propietario', t);
    END LOOP;
END
$$;

GRANT USAGE, CREATE ON SCHEMA public TO pl_propietario;

-- Nada para PUBLIC
REVOKE ALL ON SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM pl_app;

GRANT USAGE ON SCHEMA public TO pl_app;
-- (INSERT en tablas con identidad GENERATED ALWAYS no exige permiso sobre la secuencia.)

-- ---------------- D1 Usuarios ----------------
-- grupo: sin DELETE; no puede tocar es_administracion (ni al insertar: queda en false)
GRANT SELECT ON grupo TO pl_app;
GRANT INSERT (nombre, activo) ON grupo TO pl_app;
GRANT UPDATE (nombre, activo) ON grupo TO pl_app;

-- usuario: sin DELETE; UPDATE de todo salvo id y la columna generada. El NIP se puede corregir (DP-036); sigue siendo único
GRANT SELECT, INSERT ON usuario TO pl_app;
GRANT UPDATE (nip, nombre, apellidos, foto, hash_contrasena, rango, funcion,
              funcion_grupo_id, grupo_id, activo, avisar_sin_preaviso, correo, debe_cambiar_contrasena) ON usuario TO pl_app;

-- administrador: ni insertar ni borrar; solo cambiar su contrasena
GRANT SELECT ON administrador TO pl_app;
GRANT UPDATE (hash_contrasena) ON administrador TO pl_app;

-- sesion: cerrar o revocar borra la fila
GRANT SELECT, INSERT, DELETE ON sesion TO pl_app;
GRANT UPDATE (token_push) ON sesion TO pl_app;

-- ---------------- D3 Solicitudes ----------------
GRANT SELECT ON tipo_permiso TO pl_app;

GRANT SELECT, INSERT ON solicitud TO pl_app;
GRANT UPDATE (estado, companero_acepta, companero_respondio_en,
              primer_revisor_id, primera_revision_en, revisor_final_id, revision_final_en,
              motivo_rechazo, cerrada_por_id, cerrada_en, fecha_inicio, fecha_fin)
    ON solicitud TO pl_app;

GRANT SELECT, INSERT ON dias_vacaciones TO pl_app;
GRANT UPDATE (dias) ON dias_vacaciones TO pl_app;

-- ---------------- D2 Horarios ----------------
GRANT SELECT, INSERT, DELETE ON turno TO pl_app;     -- horas inmutables
GRANT UPDATE (nombre) ON turno TO pl_app;

GRANT SELECT, INSERT, DELETE ON jornada TO pl_app;   -- J5: inmutable salvo fichaje
GRANT UPDATE (entrada_real, salida_real) ON jornada TO pl_app;

GRANT SELECT, INSERT, DELETE ON traslado TO pl_app;  -- TR3
GRANT UPDATE (fecha_fin) ON traslado TO pl_app;

-- Sin seccion de permisos en el dominio; derivado de las operaciones descritas (ver LEEME):
GRANT SELECT, INSERT ON patron TO pl_app;
GRANT UPDATE (fecha_inicio, dias_semana, generado_hasta) ON patron TO pl_app;
GRANT SELECT, INSERT, DELETE ON patron_semana TO pl_app;   -- redefinir el ciclo
GRANT UPDATE (turno_id) ON patron_semana TO pl_app;
GRANT SELECT, INSERT, DELETE ON sustitucion TO pl_app;     -- anular_efectos, baja
GRANT SELECT, INSERT, DELETE ON ausencia TO pl_app;        -- anular_efectos, baja
GRANT UPDATE (fecha_inicio, fecha_fin) ON ausencia TO pl_app;  -- corregir_ausencia
GRANT SELECT, INSERT, DELETE ON voluntario TO pl_app;      -- desapuntarse, baja
GRANT SELECT, INSERT ON rechazo_voluntario TO pl_app;      -- minimo

-- ---------------- D4 Bandejas ----------------
-- Ni edicion ni borrado (DP-015)
GRANT SELECT, INSERT ON publicacion, publicacion_grupo, adjunto TO pl_app;
GRANT SELECT, INSERT ON etiqueta TO pl_app;
GRANT UPDATE (nombre) ON etiqueta TO pl_app;
GRANT SELECT, INSERT ON adjunto_solicitud TO pl_app;

COMMIT;
