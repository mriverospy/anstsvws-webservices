-- =========================================================
-- V4: recepcion de resultados de aptitud psicofisica (RF.OT7)
--     Tablas:
--       resultado_aptitud_psicofisica   registro transmitido por la EPSM
--       documento_resultado_psicofisico PDF firmado, foto y firmas (RF.OT7.2 d16 / RF.OT7.3)
--       log_transmision_psicofisica     auditoria de cada intento (RF.OT7.6)
-- =========================================================

-- ---------------------------------------------------------
-- Registro del examen
-- Los codigos de EPSM, equipo, departamento, distrito, categoria y empresa
-- se guardan como texto: son catalogos que todavia no viven en esta base
-- (RNME, DGEEC). Cuando existan, se agregan las FK en una migracion nueva.
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS resultado_aptitud_psicofisica (
    id                            BIGINT        NOT NULL AUTO_INCREMENT,

    -- Identificador del examen que apunta el codigo QR (RF.OT7.3)
    codigo_examen                 VARCHAR(60)   NOT NULL,

    -- Dato 1: EPSM emisora
    codigo_epsm                   VARCHAR(30)   NOT NULL,
    -- Dato 2: equipo psicofisico en el RNME
    codigo_equipo_rnme            VARCHAR(30)   NOT NULL,
    -- RF.OT7.3: numero de serie del equipo
    numero_serie_equipo           VARCHAR(60)   NOT NULL,
    -- Dato 3: resolucion ANTSV de homologacion o renovacion
    resolucion_numero             VARCHAR(20)   NOT NULL,
    resolucion_anio               INTEGER       NOT NULL,

    -- Dato 4
    fecha_hora_examen             DATETIME(6)   NOT NULL,

    -- Datos 5, 6, 7 y metadatos del evaluado (RF.OT7.3)
    evaluado_tipo_documento       VARCHAR(10)   NOT NULL DEFAULT 'CI',
    evaluado_nro_documento        VARCHAR(20)   NOT NULL,
    evaluado_nombre_completo      VARCHAR(200)  NOT NULL,
    evaluado_sexo                 VARCHAR(20)   NOT NULL,
    evaluado_fecha_nacimiento     DATE,
    evaluado_nacionalidad         VARCHAR(60),

    -- Datos 8 y 9: domicilio de la persona evaluada
    codigo_departamento           VARCHAR(10)   NOT NULL
        COMMENT 'Dato 8: departamento del domicilio de la persona evaluada',
    codigo_distrito               VARCHAR(10)   NOT NULL
        COMMENT 'Dato 9: distrito del domicilio de la persona evaluada',

    -- RF.OT7.3: ubicacion donde opera el equipo psicofisico
    codigo_departamento_equipo    VARCHAR(10)   NOT NULL
        COMMENT 'RF.OT7.3: departamento donde opera el equipo psicofisico',
    codigo_distrito_equipo        VARCHAR(10)   NOT NULL
        COMMENT 'RF.OT7.3: distrito donde opera el equipo psicofisico',

    -- Dato 10
    resultado_final               VARCHAR(30)   NOT NULL,
    restricciones                 VARCHAR(300),
    observaciones                 VARCHAR(1000),

    -- Dato 11
    codigo_categoria_licencia     VARCHAR(20)   NOT NULL,

    -- Datos 12 y 13
    codigo_empresa_evaluadora     VARCHAR(30)   NOT NULL,
    referencia_ubicacion_empresa  VARCHAR(300)  NOT NULL,
    latitud                       DECIMAL(10,7),
    longitud                      DECIMAL(10,7),

    -- Datos 14 y 15
    evaluador_nro_documento       VARCHAR(20)   NOT NULL,
    evaluador_nombre_completo     VARCHAR(200)  NOT NULL,

    -- Medico firmante (RF.OT7.3)
    medico_nombre_completo        VARCHAR(200)  NOT NULL,
    medico_registro_profesional   VARCHAR(40)   NOT NULL,

    -- Ubicacion en linea del documento firmado, destino del QR (RF.OT7.3)
    url_documento                 VARCHAR(500),

    -- Control de la recepcion (RF.OT7.5)
    estado_procesamiento          VARCHAR(30)   NOT NULL DEFAULT 'RECIBIDO',
    motivo_rechazo                VARCHAR(500),
    fecha_hora_recepcion          DATETIME(6)   NOT NULL,
    ip_origen                     VARCHAR(45),
    hash_payload                  VARCHAR(64),

    estado                        VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion                DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion              VARCHAR(60),
    fecha_modificacion            DATETIME(6),
    usuario_modificacion          VARCHAR(60),
    version                       BIGINT        NOT NULL DEFAULT 0,
	test_bimotricidad          VARCHAR(20) NULL,
	test_audicion              VARCHAR(20) NOT NULL,
	test_reaccion_simple       VARCHAR(20) NULL,
	test_reacciones_multiples  VARCHAR(20) NULL,
	test_anticipacion          VARCHAR(20) NULL,
	test_vision                VARCHAR(20) NOT NULL,
	test_punteo_lahy           VARCHAR(20) NULL,
	test_resistencia_monotonia VARCHAR(20) NULL,

    PRIMARY KEY (id),

    -- Idempotencia: un mismo equipo no puede transmitir dos veces el mismo examen.
    -- Si la EPSM reintenta por corte de red, el segundo intento se rechaza como duplicado.
    CONSTRAINT uk_rap_equipo_examen UNIQUE (codigo_equipo_rnme, codigo_examen),

    -- MySQL aplica los CHECK desde la version 8.0.16
    CONSTRAINT ck_rap_resultado_final
        CHECK (resultado_final IN ('APTO', 'APTO_CON_RESTRICCIONES', 'NO_APTO')),
    CONSTRAINT ck_rap_estado_procesamiento
        CHECK (estado_procesamiento IN ('RECIBIDO', 'VALIDADO', 'RECHAZADO', 'PROCESADO')),
    CONSTRAINT ck_rap_sexo
        CHECK (evaluado_sexo IN ('MASCULINO', 'FEMENINO', 'NO_ESPECIFICA')),
		
	CONSTRAINT chk_rap_bimotricidad   CHECK (test_bimotricidad          IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_audicion       CHECK (test_audicion              IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_reaccion_simp  CHECK (test_reaccion_simple       IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_anticipacion   CHECK (test_anticipacion          IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_vision         CHECK (test_vision                IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_punteo_lahy    CHECK (test_punteo_lahy           IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_reacc_multiple CHECK (test_reacciones_multiples  IN ('Aprobado','Rechazado')),
    CONSTRAINT chk_rap_monotonia      CHECK (test_resistencia_monotonia IN ('Aprobado','Rechazado')),

    INDEX ix_rap_epsm             (codigo_epsm),
    INDEX ix_rap_equipo           (codigo_equipo_rnme),
    INDEX ix_rap_documento        (evaluado_nro_documento),
    INDEX ix_rap_fecha_examen     (fecha_hora_examen),
    INDEX ix_rap_estado_proc      (estado_procesamiento),
    INDEX ix_rap_departamento     (codigo_departamento, codigo_distrito),
    INDEX ix_rap_ubicacion_equipo (codigo_departamento_equipo, codigo_distrito_equipo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Resultados de examenes de aptitud psicofisica transmitidos por las EPSM (RF.OT7)';

-- ---------------------------------------------------------
-- Adjuntos binarios del registro
-- Tabla aparte para que los listados no arrastren los binarios.
-- LONGBLOB admite hasta 4 GB (BLOB solo 64 KB, MEDIUMBLOB 16 MB).
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS documento_resultado_psicofisico (
    id                       BIGINT        NOT NULL AUTO_INCREMENT,
    resultado_id             BIGINT        NOT NULL,
    tipo                     VARCHAR(30)   NOT NULL,
    nombre_archivo           VARCHAR(255)  NOT NULL,
    tipo_mime                VARCHAR(100)  NOT NULL,
    tamanio_bytes            BIGINT        NOT NULL,
    hash_sha256              VARCHAR(64)   NOT NULL,
    firmado_electronicamente BOOLEAN       NOT NULL DEFAULT FALSE,
    contenido                LONGBLOB      NOT NULL,

    fecha_creacion           DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion         VARCHAR(60),
    fecha_modificacion       DATETIME(6),
    usuario_modificacion     VARCHAR(60),
    version                  BIGINT        NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_drp_resultado_tipo UNIQUE (resultado_id, tipo),
    CONSTRAINT ck_drp_tipo CHECK (tipo IN
        ('PDF_RESULTADO', 'FOTOGRAFIA_EVALUADO', 'FIRMA_EVALUADO', 'FIRMA_EVALUADOR')),
    CONSTRAINT fk_drp_resultado FOREIGN KEY (resultado_id)
        REFERENCES resultado_aptitud_psicofisica (id) ON DELETE CASCADE,

    INDEX ix_drp_resultado (resultado_id),
    INDEX ix_drp_hash      (hash_sha256)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------
-- Auditoria de transmisiones (RF.OT7.6)
-- Se escribe siempre, haya o no registro persistido. Append-only.
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS log_transmision_psicofisica (
    id                    BIGINT        NOT NULL AUTO_INCREMENT,
    fecha_hora            DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    codigo_epsm           VARCHAR(30),
    codigo_equipo_rnme    VARCHAR(30),
    codigo_examen         VARCHAR(60),
    usuario               VARCHAR(60),
    ip_origen             VARCHAR(45),
    exito                 BOOLEAN       NOT NULL,
    estado_http           INTEGER       NOT NULL,
    codigo_error          VARCHAR(20),
    mensaje               VARCHAR(1000),
    resultado_id          BIGINT,
    hash_payload          VARCHAR(64),
    tamanio_payload_bytes BIGINT,
    duracion_ms           INTEGER,

    PRIMARY KEY (id),
    CONSTRAINT fk_ltp_resultado FOREIGN KEY (resultado_id)
        REFERENCES resultado_aptitud_psicofisica (id) ON DELETE SET NULL,

    INDEX ix_ltp_fecha (fecha_hora),
    INDEX ix_ltp_epsm  (codigo_epsm, fecha_hora),
    INDEX ix_ltp_exito (exito)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
  COMMENT='Log de intentos de transmision de resultados psicofisicos, exitosos y fallidos (RF.OT7.6)';

-- ---------------------------------------------------------
-- Permisos del modulo (RF.OT7.4)
-- ---------------------------------------------------------
INSERT INTO permiso (codigo, descripcion, modulo, usuario_creacion) VALUES
    ('psicofisico:transmitir', 'Transmitir resultados de aptitud psicofisica', 'psicofisico', 'SYSTEM'),
    ('psicofisico:ver',        'Consultar resultados de aptitud psicofisica',  'psicofisico', 'SYSTEM'),
    ('psicofisico:descargar',  'Descargar el PDF firmado del resultado',       'psicofisico', 'SYSTEM'),
    ('psicofisico:auditar',    'Consultar el log de transmisiones',            'psicofisico', 'SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;

-- El rol que se le asigna a cada EPSM habilitada a transmitir
INSERT INTO rol (codigo, descripcion, usuario_creacion)
VALUES ('ROLE_EPSM', 'Empresa prestadora de servicios medicos habilitada', 'SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;

INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo = 'psicofisico:transmitir'
 WHERE r.codigo = 'ROLE_EPSM'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ROLE_ADMIN recibe los cuatro permisos nuevos
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
 CROSS JOIN permiso p
 WHERE r.codigo = 'ROLE_ADMIN'
   AND p.modulo = 'psicofisico'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ---------------------------------------------------------
-- La EPSM se identifica con su codigo para validar que solo transmita lo suyo
-- ---------------------------------------------------------
ALTER TABLE usuario
    ADD COLUMN codigo_epsm VARCHAR(30),
    ADD INDEX ix_usuario_codigo_epsm (codigo_epsm);
