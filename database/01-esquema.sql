-- =====================================================================
-- 01-esquema.sql  |  Base de datos de turnos de la Policia Local
-- PostgreSQL 18, sin extensiones. Solo DDL. Datos ficticios (ninguno aqui).
-- 21 tablas en orden sin ciclos. Una sola transaccion.
-- Fuente: trabajo/integracion/05-MODELO-INTEGRADO.md y trabajo/dominios/*.md
-- =====================================================================
BEGIN;

-- =====================================================================
-- D1 USUARIOS
-- =====================================================================

CREATE TABLE grupo (
    id                bigint  GENERATED ALWAYS AS IDENTITY,
    nombre            text    NOT NULL,
    es_administracion boolean NOT NULL DEFAULT false,
    activo            boolean NOT NULL DEFAULT true,
    CONSTRAINT pk_grupo PRIMARY KEY (id),
    CONSTRAINT uq_grupo_nombre UNIQUE (nombre),
    CONSTRAINT ck_grupo_nombre CHECK (nombre <> ''),
    CONSTRAINT ck_grupo_admin_activa CHECK (activo OR NOT es_administracion),
    -- Destino de la FK compuesta de usuario (DEC-42)
    CONSTRAINT uq_grupo_id_admin UNIQUE (id, es_administracion)
);
-- Puede haber varios grupos de Administracion: cada uno con su patron (DEC-68)

CREATE TABLE usuario (
    id                bigint  GENERATED ALWAYS AS IDENTITY,
    nip               text    NOT NULL,
    nombre            text    NOT NULL,
    apellidos         text    NOT NULL,
    foto              bytea,
    hash_contrasena   text    NOT NULL,
    debe_cambiar_contrasena boolean NOT NULL DEFAULT true,
    rango         text    NOT NULL DEFAULT 'agente',
    funcion           text,
    funcion_grupo_id  bigint,
    grupo_id          bigint,
    en_administracion boolean GENERATED ALWAYS AS (rango <> 'agente') STORED,
    activo            boolean NOT NULL DEFAULT true,
    avisar_sin_preaviso boolean NOT NULL DEFAULT false,
    correo            text,
    CONSTRAINT pk_usuario PRIMARY KEY (id),
    CONSTRAINT uq_usuario_nip UNIQUE (nip),
    CONSTRAINT ck_usuario_nip CHECK (nip <> ''),
    CONSTRAINT ck_usuario_correo CHECK (correo LIKE '%_@_%'),
    CONSTRAINT ck_usuario_nombre CHECK (nombre <> ''),
    CONSTRAINT ck_usuario_apellidos CHECK (apellidos <> ''),
    CONSTRAINT ck_usuario_rango CHECK (rango IN ('agente','inspector','intendente','jefatura')),
    CONSTRAINT ck_usuario_funcion CHECK (funcion IN ('oficial','suboficial')),
    -- FK1 (DEC-42): MATCH SIMPLE (por defecto); con grupo_id nulo no se comprueba
    CONSTRAINT fk1_usuario_grupo FOREIGN KEY (grupo_id, en_administracion)
        REFERENCES grupo (id, es_administracion) ON DELETE NO ACTION ON UPDATE NO ACTION,
    -- G1: inspector e intendente siempre tienen grupo (Administracion por FK1)
    CONSTRAINT g1 CHECK (rango = 'agente' OR grupo_id IS NOT NULL),
    -- C1: hay grupo de la funcion si y solo si hay funcion
    CONSTRAINT c1 CHECK ((funcion IS NULL) = (funcion_grupo_id IS NULL)),
    -- C2: la funcion la ejerce un usuario activo, rango agente, en el grupo donde se asigno
    CONSTRAINT c2 CHECK (funcion IS NULL OR (activo AND rango = 'agente'
                         AND grupo_id IS NOT NULL AND funcion_grupo_id = grupo_id))
);
-- U1: como mucho un oficial y un suboficial por grupo
CREATE UNIQUE INDEX uq_usuario_funcion_grupo ON usuario (grupo_id, funcion) WHERE funcion IS NOT NULL;
-- I1: agentes de un grupo y FK1
CREATE INDEX idx_usuario_grupo ON usuario (grupo_id);

CREATE TABLE administrador (
    id              bigint GENERATED ALWAYS AS IDENTITY,
    nombre_usuario         text   NOT NULL,
    hash_contrasena text   NOT NULL,
    CONSTRAINT pk_administrador PRIMARY KEY (id),
    CONSTRAINT uq_administrador_usuario UNIQUE (nombre_usuario),
    CONSTRAINT ck_administrador_usuario CHECK (nombre_usuario <> '')
);

CREATE TABLE sesion (
    id               bigint      GENERATED ALWAYS AS IDENTITY,
    usuario_id        bigint,
    administrador_id bigint,
    token_hash       text        NOT NULL,
    caduca_en        timestamptz NOT NULL,
    token_push       text,
    CONSTRAINT pk_sesion PRIMARY KEY (id),
    CONSTRAINT fk_sesion_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE NO ACTION,
    CONSTRAINT fk_sesion_administrador FOREIGN KEY (administrador_id)
        REFERENCES administrador (id) ON DELETE CASCADE,
    CONSTRAINT uq_sesion_token UNIQUE (token_hash),
    CONSTRAINT ck_sesion_titular CHECK (num_nonnulls(usuario_id, administrador_id) = 1)
);
CREATE INDEX idx_sesion_usuario ON sesion (usuario_id);

-- =====================================================================
-- D3 SOLICITUDES (tipo_permiso, solicitud, dias_vacaciones)
-- solicitud va antes que sustitucion y ausencia (D2)
-- =====================================================================

CREATE TABLE tipo_permiso (
    id         bigint  GENERATED ALWAYS AS IDENTITY,
    nombre     text    NOT NULL,
    es_derecho boolean NOT NULL,
    CONSTRAINT pk_tipo_permiso PRIMARY KEY (id),
    CONSTRAINT uq_tipo_permiso_nombre UNIQUE (nombre),
    CONSTRAINT ck_tipo_permiso_nombre CHECK (btrim(nombre) <> '')
);

CREATE TABLE solicitud (
    id                      bigint      GENERATED ALWAYS AS IDENTITY,
    tipo                    text        NOT NULL,
    tipo_permiso_id         bigint,
    solicitante_id          bigint      NOT NULL,
    companero_id            bigint,
    fecha_inicio            date        NOT NULL,
    fecha_fin               date,
    justificacion           text,
    creada_en               timestamptz NOT NULL DEFAULT now(),
    estado                  text        NOT NULL,
    companero_acepta        boolean,
    companero_respondio_en  timestamptz,
    primer_revisor_id       bigint,
    primera_revision_en     timestamptz,
    revisor_final_id        bigint,
    revision_final_en       timestamptz,
    motivo_rechazo          text,
    cerrada_por_id          bigint,
    cerrada_en              timestamptz,
    CONSTRAINT pk_solicitud PRIMARY KEY (id),
    CONSTRAINT fk_solicitud_tipo_permiso FOREIGN KEY (tipo_permiso_id) REFERENCES tipo_permiso (id),
    CONSTRAINT fk_solicitud_solicitante FOREIGN KEY (solicitante_id) REFERENCES usuario (id),
    CONSTRAINT fk_solicitud_companero FOREIGN KEY (companero_id) REFERENCES usuario (id),
    CONSTRAINT fk_solicitud_primer_revisor FOREIGN KEY (primer_revisor_id) REFERENCES usuario (id),
    CONSTRAINT fk_solicitud_revisor_final FOREIGN KEY (revisor_final_id) REFERENCES usuario (id),
    CONSTRAINT fk_solicitud_cerrada_por FOREIGN KEY (cerrada_por_id) REFERENCES usuario (id),
    CONSTRAINT ck_solicitud_tipo CHECK (tipo IN ('cambio_turno','vacaciones','dia_libre','permiso','baja_medica')),

    CONSTRAINT s1_permiso_con_tipo CHECK ((tipo = 'permiso') = (tipo_permiso_id IS NOT NULL)),

    CONSTRAINT s2_companero_solo_cambio CHECK ((tipo = 'cambio_turno') = (companero_id IS NOT NULL)),
    CONSTRAINT s2_companero_distinto CHECK (companero_id IS NULL OR companero_id <> solicitante_id),

    CONSTRAINT s3_rango CHECK (fecha_fin IS NULL OR fecha_fin >= fecha_inicio),
    CONSTRAINT s3_solo_baja_abierta CHECK (fecha_fin IS NOT NULL OR tipo = 'baja_medica'),

    CONSTRAINT s4_justificacion_solo_cambio CHECK ((tipo = 'cambio_turno') = (justificacion IS NOT NULL)),
    CONSTRAINT s4_justificacion_no_vacia CHECK (justificacion IS NULL OR btrim(justificacion) <> ''),

    CONSTRAINT s5_estado_valido CHECK (estado IN ('espera_companero','primera_revision','revision_final',
                                                  'aprobada','rechazada','cancelada','anulada')),
    CONSTRAINT s5_espera_solo_cambio CHECK (estado <> 'espera_companero' OR tipo = 'cambio_turno'),
    CONSTRAINT s5_baja_aprobada CHECK (tipo <> 'baja_medica' OR estado IN ('aprobada','anulada')),

    CONSTRAINT s6_respuesta_completa CHECK (
        (companero_acepta IS NULL) = (companero_respondio_en IS NULL)),
    CONSTRAINT s6_respuesta_solo_cambio CHECK (tipo = 'cambio_turno' OR companero_acepta IS NULL),
    CONSTRAINT s6_no_cierra CHECK (companero_acepta IS NOT FALSE OR estado = 'rechazada'),
    CONSTRAINT s6_espera_sin_respuesta CHECK (estado <> 'espera_companero' OR companero_acepta IS NULL),
    CONSTRAINT s6_aceptacion_previa CHECK (
        tipo <> 'cambio_turno' OR estado IN ('espera_companero','cancelada','rechazada') OR companero_acepta IS TRUE),
    CONSTRAINT s6_rechazo_tras_respuesta CHECK (
        tipo <> 'cambio_turno' OR estado <> 'rechazada' OR companero_acepta IS NOT NULL),
    CONSTRAINT s6_no_sin_revisiones CHECK (
        companero_acepta IS NOT FALSE OR (primer_revisor_id IS NULL AND revisor_final_id IS NULL)),

    CONSTRAINT s7_primera_completa CHECK ((primer_revisor_id IS NULL) = (primera_revision_en IS NULL)),
    CONSTRAINT s7_final_completa CHECK ((revisor_final_id IS NULL) = (revision_final_en IS NULL)),
    CONSTRAINT s7_pendiente_sin_revision CHECK (
        estado NOT IN ('espera_companero','primera_revision')
        OR (primer_revisor_id IS NULL AND revisor_final_id IS NULL)),
    CONSTRAINT s7_final_pendiente CHECK (estado <> 'revision_final' OR revisor_final_id IS NULL),
    CONSTRAINT s7_aprobada_con_final CHECK (
        estado NOT IN ('aprobada','anulada') OR tipo IN ('baja_medica','permiso') OR revisor_final_id IS NOT NULL),
    CONSTRAINT s7_baja_sin_revision CHECK (
        tipo <> 'baja_medica' OR (primer_revisor_id IS NULL AND revisor_final_id IS NULL)),
    CONSTRAINT s7_rechazo_con_revisor CHECK (
        estado <> 'rechazada' OR companero_acepta IS FALSE
        OR primer_revisor_id IS NOT NULL OR revisor_final_id IS NOT NULL),
    CONSTRAINT s7_cancelada_sin_final CHECK (estado <> 'cancelada' OR revisor_final_id IS NULL),
    CONSTRAINT s7_primer_revisor_ajeno CHECK (
        primer_revisor_id IS NULL
        OR (primer_revisor_id <> solicitante_id AND primer_revisor_id IS DISTINCT FROM companero_id)),

    CONSTRAINT s8_motivo_si_rechaza_revisor CHECK (
        (motivo_rechazo IS NOT NULL) = (estado = 'rechazada' AND companero_acepta IS NOT FALSE)),
    CONSTRAINT s8_motivo_no_vacio CHECK (motivo_rechazo IS NULL OR btrim(motivo_rechazo) <> ''),

    CONSTRAINT s9_cierre_completo CHECK ((cerrada_por_id IS NULL) = (cerrada_en IS NULL)),
    CONSTRAINT s9_cierre_si_cancela_o_anula CHECK ((cerrada_en IS NOT NULL) = (estado IN ('cancelada','anulada')))
);
CREATE INDEX idx_solicitud_solicitante ON solicitud (solicitante_id);
CREATE INDEX idx_solicitud_companero ON solicitud (companero_id);
-- Como mucho una baja medica abierta por usuario (V-6; DEC-38, 39)
CREATE UNIQUE INDEX uq_baja_abierta ON solicitud (solicitante_id)
    WHERE tipo = 'baja_medica' AND estado = 'aprobada' AND fecha_fin IS NULL;

CREATE TABLE adjunto_solicitud (
    id             bigint GENERATED ALWAYS AS IDENTITY,
    solicitud_id   bigint NOT NULL,
    nombre_archivo text   NOT NULL,
    tipo_mime      text   NOT NULL,
    contenido      bytea  NOT NULL,
    CONSTRAINT pk_adjunto_solicitud PRIMARY KEY (id),
    CONSTRAINT fk_adjunto_solicitud_solicitud FOREIGN KEY (solicitud_id)
        REFERENCES solicitud (id) ON DELETE NO ACTION,
    CONSTRAINT ck_adjunto_solicitud_nombre CHECK (btrim(nombre_archivo) <> ''),
    CONSTRAINT ck_adjunto_solicitud_tipo CHECK (tipo_mime IN ('image/jpeg', 'image/png', 'application/pdf')),
    CONSTRAINT ck_adjunto_solicitud_tamano CHECK (octet_length(contenido) BETWEEN 1 AND 10485760)
);
CREATE INDEX idx_adjunto_solicitud_solicitud ON adjunto_solicitud (solicitud_id);

CREATE TABLE dias_vacaciones (
    usuario_id bigint  NOT NULL,
    anio      integer NOT NULL,
    dias      integer NOT NULL,
    CONSTRAINT pk_dias_vacaciones PRIMARY KEY (usuario_id, anio),
    CONSTRAINT fk_dias_vacaciones_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT ck_dias_vacaciones_dias CHECK (dias >= 0)
);

-- =====================================================================
-- D2 HORARIOS
-- =====================================================================

CREATE TABLE turno (
    id          bigint GENERATED ALWAYS AS IDENTITY,
    nombre      text   NOT NULL,
    hora_inicio time   NOT NULL,
    hora_fin    time   NOT NULL,
    CONSTRAINT pk_turno PRIMARY KEY (id),
    CONSTRAINT ck_turno_nombre CHECK (nombre <> ''),
    -- T1: dura mas de 0 y menos de 24 h; si fin < inicio acaba al dia siguiente
    CONSTRAINT t1 CHECK (hora_inicio <> hora_fin AND hora_inicio < '24:00' AND hora_fin < '24:00'),
    -- T2: una franja es un turno
    CONSTRAINT t2_franja_unica UNIQUE (hora_inicio, hora_fin)
);

CREATE TABLE patron (
    id             bigint  GENERATED ALWAYS AS IDENTITY,
    grupo_id       bigint  NOT NULL,
    fecha_inicio   date    NOT NULL,
    dias_semana    integer NOT NULL,
    generado_hasta date,
    CONSTRAINT pk_patron PRIMARY KEY (id),
    CONSTRAINT uq_patron_grupo UNIQUE (grupo_id),
    CONSTRAINT fk_patron_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id),
    CONSTRAINT ck_patron_dias_semana CHECK (dias_semana IN (5, 7)),
    -- P1: en 5x2 la semana empieza en lunes
    CONSTRAINT p1 CHECK (dias_semana = 7 OR extract(isodow FROM fecha_inicio) = 1)
);

CREATE TABLE patron_semana (
    id        bigint  GENERATED ALWAYS AS IDENTITY,
    patron_id bigint  NOT NULL,
    posicion  integer NOT NULL,
    turno_id  bigint,
    CONSTRAINT pk_patron_semana PRIMARY KEY (id),
    CONSTRAINT fk_patron_semana_patron FOREIGN KEY (patron_id) REFERENCES patron (id) ON DELETE CASCADE,
    CONSTRAINT fk_patron_semana_turno FOREIGN KEY (turno_id) REFERENCES turno (id),
    CONSTRAINT ck_patron_semana_posicion CHECK (posicion >= 1),
    CONSTRAINT uq_patron_semana_posicion UNIQUE (patron_id, posicion)
);

CREATE TABLE traslado (
    id            bigint      GENERATED ALWAYS AS IDENTITY,
    usuario_id     bigint      NOT NULL,
    grupo_id      bigint      NOT NULL,
    fecha_inicio  date        NOT NULL,
    fecha_fin     date        NOT NULL,
    creado_por_id bigint      NOT NULL,
    creado_en     timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_traslado PRIMARY KEY (id),
    CONSTRAINT fk_traslado_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_traslado_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id),
    CONSTRAINT fk_traslado_creado_por FOREIGN KEY (creado_por_id) REFERENCES usuario (id),
    CONSTRAINT ck_traslado_rango CHECK (fecha_fin >= fecha_inicio)
);
-- TR1
CREATE INDEX idx_traslado_usuario_inicio ON traslado (usuario_id, fecha_inicio);

CREATE TABLE jornada (
    id              bigint      GENERATED ALWAYS AS IDENTITY,
    usuario_id       bigint      NOT NULL,
    fecha           date        NOT NULL,
    turno_id        bigint      NOT NULL,
    grupo_id        bigint      NOT NULL,
    asignada_por_id bigint,
    asignada_en     timestamptz,
    traslado_id     bigint,
    entrada_real    timestamptz,
    salida_real     timestamptz,
    CONSTRAINT pk_jornada PRIMARY KEY (id),
    CONSTRAINT fk_jornada_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_jornada_turno FOREIGN KEY (turno_id) REFERENCES turno (id),
    CONSTRAINT fk_jornada_grupo FOREIGN KEY (grupo_id) REFERENCES grupo (id),
    CONSTRAINT fk_jornada_asignada_por FOREIGN KEY (asignada_por_id) REFERENCES usuario (id),
    CONSTRAINT fk_jornada_traslado FOREIGN KEY (traslado_id) REFERENCES traslado (id) ON DELETE NO ACTION,
    -- J2: tres estados excluyentes (planificada, cobertura, traslado)
    CONSTRAINT jornada_asignacion CHECK (
        num_nulls(asignada_por_id, asignada_en) IN (0, 2)
        AND (traslado_id IS NULL OR asignada_por_id IS NULL)),
    -- Fichaje basico: la salida exige entrada y es posterior
    CONSTRAINT ck_jornada_fichaje CHECK (
        salida_real IS NULL OR (entrada_real IS NOT NULL AND salida_real > entrada_real))
);
-- J1a: planificadas y de traslado; J1b: coberturas
CREATE UNIQUE INDEX j1a ON jornada (usuario_id, fecha, turno_id) WHERE asignada_por_id IS NULL;
CREATE UNIQUE INDEX j1b ON jornada (usuario_id, fecha, turno_id) WHERE asignada_por_id IS NOT NULL;
-- J3, J4
CREATE INDEX idx_jornada_grupo_fecha ON jornada (grupo_id, fecha);
CREATE INDEX idx_jornada_usuario_fecha ON jornada (usuario_id, fecha);

CREATE TABLE sustitucion (
    id           bigint GENERATED ALWAYS AS IDENTITY,
    jornada_id   bigint NOT NULL,
    sustituto_id bigint NOT NULL,
    solicitud_id bigint NOT NULL,
    CONSTRAINT pk_sustitucion PRIMARY KEY (id),
    CONSTRAINT uq_sustitucion_jornada UNIQUE (jornada_id),
    CONSTRAINT fk_sustitucion_jornada FOREIGN KEY (jornada_id) REFERENCES jornada (id) ON DELETE RESTRICT,
    CONSTRAINT fk_sustitucion_sustituto FOREIGN KEY (sustituto_id) REFERENCES usuario (id),
    CONSTRAINT fk_sustitucion_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud (id) ON DELETE RESTRICT
);
CREATE INDEX idx_sustitucion_sustituto ON sustitucion (sustituto_id);
CREATE INDEX idx_sustitucion_solicitud ON sustitucion (solicitud_id);

CREATE TABLE ausencia (
    id           bigint GENERATED ALWAYS AS IDENTITY,
    usuario_id    bigint NOT NULL,
    fecha_inicio date   NOT NULL,
    fecha_fin    date,
    solicitud_id bigint NOT NULL,
    CONSTRAINT pk_ausencia PRIMARY KEY (id),
    CONSTRAINT fk_ausencia_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id),
    CONSTRAINT fk_ausencia_solicitud FOREIGN KEY (solicitud_id) REFERENCES solicitud (id) ON DELETE RESTRICT,
    CONSTRAINT uq_ausencia_solicitud UNIQUE (solicitud_id),
    CONSTRAINT ck_ausencia_rango CHECK (fecha_fin >= fecha_inicio)
);
CREATE INDEX idx_ausencia_usuario_inicio ON ausencia (usuario_id, fecha_inicio);

CREATE TABLE voluntario (
    id          bigint      GENERATED ALWAYS AS IDENTITY,
    usuario_id   bigint      NOT NULL,
    inscrito_en timestamptz NOT NULL DEFAULT now(),
    CONSTRAINT pk_voluntario PRIMARY KEY (id),
    CONSTRAINT uq_voluntario_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_voluntario_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);

CREATE TABLE rechazo_voluntario (
    id        bigint GENERATED ALWAYS AS IDENTITY,
    usuario_id bigint NOT NULL,
    fecha     date   NOT NULL,
    CONSTRAINT pk_rechazo_voluntario PRIMARY KEY (id),
    CONSTRAINT fk_rechazo_voluntario_usuario FOREIGN KEY (usuario_id) REFERENCES usuario (id)
);
CREATE INDEX idx_rechazo_voluntario_usuario_fecha ON rechazo_voluntario (usuario_id, fecha);

-- =====================================================================
-- D4 BANDEJAS
-- =====================================================================

CREATE TABLE etiqueta (
    id     bigint GENERATED ALWAYS AS IDENTITY,
    nombre text   NOT NULL,
    CONSTRAINT pk_etiqueta PRIMARY KEY (id),
    CONSTRAINT uq_etiqueta_nombre UNIQUE (nombre),
    CONSTRAINT ck_etiqueta_nombre CHECK (btrim(nombre) <> '')
);

CREATE TABLE publicacion (
    id           bigint      GENERATED ALWAYS AS IDENTITY,
    autor_id     bigint      NOT NULL,
    titulo       text        NOT NULL,
    texto        text        NOT NULL,
    publicada_en timestamptz NOT NULL DEFAULT now(),
    datos        jsonb,
    etiqueta_id  bigint,
    CONSTRAINT pk_publicacion PRIMARY KEY (id),
    CONSTRAINT fk_publicacion_autor FOREIGN KEY (autor_id) REFERENCES usuario (id) ON DELETE NO ACTION,
    CONSTRAINT fk_publicacion_etiqueta FOREIGN KEY (etiqueta_id) REFERENCES etiqueta (id),
    CONSTRAINT ck_publicacion_titulo CHECK (btrim(titulo) <> ''),
    CONSTRAINT ck_publicacion_datos CHECK (datos IS NULL OR jsonb_typeof(datos) = 'object')
);

CREATE TABLE publicacion_grupo (
    publicacion_id bigint NOT NULL,
    grupo_id       bigint NOT NULL,
    CONSTRAINT pk_publicacion_grupo PRIMARY KEY (publicacion_id, grupo_id),
    CONSTRAINT fk_publicacion_grupo_publicacion FOREIGN KEY (publicacion_id)
        REFERENCES publicacion (id) ON DELETE NO ACTION,
    CONSTRAINT fk_publicacion_grupo_grupo FOREIGN KEY (grupo_id)
        REFERENCES grupo (id) ON DELETE NO ACTION
);
CREATE INDEX idx_publicacion_grupo_grupo ON publicacion_grupo (grupo_id, publicacion_id);

CREATE TABLE adjunto (
    id             bigint GENERATED ALWAYS AS IDENTITY,
    publicacion_id bigint NOT NULL,
    nombre_archivo text   NOT NULL,
    tipo_mime      text   NOT NULL,
    contenido      bytea  NOT NULL,
    CONSTRAINT pk_adjunto PRIMARY KEY (id),
    CONSTRAINT fk_adjunto_publicacion FOREIGN KEY (publicacion_id)
        REFERENCES publicacion (id) ON DELETE NO ACTION,
    CONSTRAINT ck_adjunto_nombre CHECK (btrim(nombre_archivo) <> ''),
    CONSTRAINT ck_adjunto_tipo CHECK (tipo_mime IN ('image/jpeg', 'image/png', 'application/pdf')),
    CONSTRAINT ck_adjunto_tamano CHECK (octet_length(contenido) BETWEEN 1 AND 10485760)
);
CREATE INDEX idx_adjunto_publicacion ON adjunto (publicacion_id);

-- =====================================================================
-- COMENTARIOS DE TABLA
-- =====================================================================
COMMENT ON TABLE grupo IS 'Grupo de agentes que comparte cuadrante; los de mandos y jefatura son de Administracion.';
COMMENT ON TABLE usuario IS 'Policia con acceso a la aplicacion (cualquier rango); nunca se borra, se da de baja.';
COMMENT ON TABLE administrador IS 'Cuenta tecnica aparte, sin grupo ni turnos; se crea al desplegar.';
COMMENT ON TABLE sesion IS 'Token de refresco vigente de un usuario o de un administrador; cerrar sesion borra la fila.';
COMMENT ON TABLE tipo_permiso IS 'Lista corta de permisos y licencias del convenio, con la marca de derecho.';
COMMENT ON TABLE solicitud IS 'Peticion de cambio de turno, vacaciones, dia libre, permiso o baja medica, con su recorrido de estados.';
COMMENT ON TABLE dias_vacaciones IS 'Limite anual de vacaciones de un usuario cuando difiere de 22 dias; los gastados se calculan.';
COMMENT ON TABLE turno IS 'Franja horaria (inicio y fin); si fin es menor que inicio acaba al dia siguiente.';
COMMENT ON TABLE patron IS 'Ciclo de semanas de un grupo (7x7 o 5x2) a partir del cual se genera el cuadrante.';
COMMENT ON TABLE patron_semana IS 'Posicion del ciclo de un patron: un turno o libre (turno_id nulo).';
COMMENT ON TABLE traslado IS 'Traslado temporal de un usuario a otro grupo entre dos fechas; el origen es usuario.grupo_id.';
COMMENT ON TABLE jornada IS 'Un usuario trabaja un turno un dia para un grupo: planificada, cobertura manual o de traslado; inmutable salvo el fichaje (entrada_real, salida_real).';
COMMENT ON TABLE sustitucion IS 'Efecto de un intercambio aprobado: otro usuario ejecuta la jornada del titular.';
COMMENT ON TABLE ausencia IS 'El usuario no trabaja entre dos fechas (fin nulo = baja abierta); copia de datos de la solicitud.';
COMMENT ON TABLE voluntario IS 'Inscripcion de un usuario en la lista de voluntarios para coberturas.';
COMMENT ON TABLE rechazo_voluntario IS 'Rechazo o falta de respuesta de un usuario a una cobertura (la "x"), por fecha.';
COMMENT ON TABLE publicacion IS 'Novedad publicada una vez por cualquier usuario, para todos o para algunos grupos; no se edita ni se borra.';
COMMENT ON TABLE publicacion_grupo IS 'Grupos destinatarios de una publicacion (relacion N:M).';
COMMENT ON TABLE adjunto_solicitud IS 'Imagen o PDF (hasta 10 MB) adjunto a una solicitud; puede contener datos de salud (DEC-79).';
COMMENT ON TABLE adjunto IS 'Archivo (JPEG, PNG o PDF, hasta 10 MB) adjunto a una publicacion.';

-- =====================================================================
-- COMENTARIOS DE COLUMNA
-- =====================================================================
COMMENT ON TABLE etiqueta IS 'Tema de una publicacion; los nombres se pueden renombrar (DEC-77).';
COMMENT ON COLUMN usuario.debe_cambiar_contrasena IS 'Verdadero hasta el primer cambio de contrasena (DEC-75).';
COMMENT ON COLUMN usuario.correo IS 'Correo para avisos a oficial e inspector; opcional (DEC-70).';
COMMENT ON COLUMN usuario.avisar_sin_preaviso IS 'Puede ausentarse sin preaviso: avisa si su grupo esta en el minimo. Solo visible para mandos (DEC-69).';
COMMENT ON COLUMN usuario.en_administracion IS 'Generada: verdadero si el rango no es agente; permite que la FK compuesta fuerce el grupo de Administracion.';
COMMENT ON COLUMN usuario.funcion_grupo_id IS 'Grupo en el que se asigno la funcion; debe igualar grupo_id mientras haya funcion (impide trasladar a un mando con su funcion).';
COMMENT ON COLUMN sesion.token_push IS 'Token de notificaciones push; solo en sesiones de usuario desde el movil.';
COMMENT ON COLUMN jornada.asignada_por_id IS 'Agente (inspector) que asigno la cobertura; nulo en planificadas y de traslado.';
COMMENT ON COLUMN jornada.asignada_en IS 'Instante de la asignacion de la cobertura; nulo si asignada_por_id es nulo.';
COMMENT ON COLUMN jornada.traslado_id IS 'Traslado que genero la jornada; no nulo = jornada de traslado (excluye a la cobertura).';
COMMENT ON COLUMN jornada.entrada_real IS 'Fichaje: instante real de entrada; nulo si aun no ha fichado.';
COMMENT ON COLUMN jornada.salida_real IS 'Fichaje: instante real de salida; exige entrada_real y ser posterior.';
COMMENT ON COLUMN patron.generado_hasta IS 'Ultima fecha con cuadrante generado; nulo = aun no generado.';
COMMENT ON COLUMN patron_semana.posicion IS 'Orden de la semana dentro del ciclo, desde 1.';
COMMENT ON COLUMN tipo_permiso.es_derecho IS 'Verdadero = derecho que se admite siempre; falso = licencia que depende de informe y puede denegarse.';
COMMENT ON COLUMN solicitud.companero_id IS 'Agente con quien se intercambia el turno; solo en cambios de turno.';
COMMENT ON COLUMN solicitud.companero_acepta IS 'Respuesta del companero (nulo = sin responder); solo en cambios de turno.';
COMMENT ON COLUMN solicitud.companero_respondio_en IS 'Instante en que respondio el companero.';
COMMENT ON COLUMN solicitud.primer_revisor_id IS 'Jefe de turno del grupo activo que hizo la primera revision; nulo si no la hubo.';
COMMENT ON COLUMN solicitud.revisor_final_id IS 'Inspector o intendente que hizo la revision final; nulo en bajas medicas o si no la hubo.';
COMMENT ON COLUMN solicitud.cerrada_por_id IS 'Quien cancelo o anulo la solicitud; cancelacion y anulacion comparten cerrada_*.';
COMMENT ON COLUMN solicitud.cerrada_en IS 'Instante de cancelacion o anulacion; solo informado en esos dos estados.';
COMMENT ON COLUMN dias_vacaciones.anio IS 'Anio al que pertenecen los dias. Se pueden usar hasta el 31 de enero del anio siguiente.';
COMMENT ON COLUMN publicacion.datos IS 'Objeto JSON opcional para datos variables; nada que decida permisos o destinatarios va dentro.';

COMMIT;
