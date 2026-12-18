-- =========================================================
-- V2: tabla de ejemplo (plantilla para nuevas entidades)
--     Borrar cuando existan las tablas reales.
-- =========================================================

CREATE TABLE IF NOT EXISTS dummy (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    codigo               VARCHAR(30)   NOT NULL,
    descripcion          VARCHAR(255)  NOT NULL,
    monto                DECIMAL(15,2),
    fecha_vigencia       DATE,
    tipo_documento       VARCHAR(30),
    estado               VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion     VARCHAR(60),
    fecha_modificacion   DATETIME(6),
    usuario_modificacion VARCHAR(60),
    version              BIGINT        NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_dummy_codigo UNIQUE (codigo),
    INDEX ix_dummy_estado      (estado),
    -- La collation *_ci ya compara sin distinguir mayusculas:
    -- no hace falta el indice sobre LOWER(descripcion) de PostgreSQL.
    INDEX ix_dummy_descripcion (descripcion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
