-- =========================================================
-- V1: esquema base, auditoria y seguridad (MySQL 8)
-- =========================================================

-- ---------------------------------------------------------
-- Usuarios y roles
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS usuario (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    username             VARCHAR(60)   NOT NULL,
    password             VARCHAR(255)  NOT NULL,
    nombre               VARCHAR(120)  NOT NULL,
    apellido             VARCHAR(120)  NOT NULL,
    email                VARCHAR(150)  NOT NULL,
    documento            VARCHAR(30),
    estado               VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion     VARCHAR(60),
    fecha_modificacion   DATETIME(6),
    usuario_modificacion VARCHAR(60),
    version              BIGINT        NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_usuario_username UNIQUE (username),
    CONSTRAINT uk_usuario_email    UNIQUE (email),
    INDEX ix_usuario_estado    (estado),
    INDEX ix_usuario_documento (documento)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS rol (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    codigo               VARCHAR(50)   NOT NULL,
    descripcion          VARCHAR(200)  NOT NULL,
    estado               VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion     VARCHAR(60),
    fecha_modificacion   DATETIME(6),
    usuario_modificacion VARCHAR(60),
    version              BIGINT        NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_rol_codigo UNIQUE (codigo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- En MySQL las FK deben declararse a nivel de tabla:
-- un REFERENCES junto a la columna se ignora sin dar error.
CREATE TABLE IF NOT EXISTS usuario_rol (
    usuario_id BIGINT NOT NULL,
    rol_id     BIGINT NOT NULL,

    PRIMARY KEY (usuario_id, rol_id),
    CONSTRAINT fk_usuario_rol_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuario (id) ON DELETE CASCADE,
    CONSTRAINT fk_usuario_rol_rol FOREIGN KEY (rol_id)
        REFERENCES rol (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------
-- Datos semilla
-- ---------------------------------------------------------
INSERT INTO rol (codigo, descripcion, usuario_creacion)
VALUES ('ROLE_ADMIN', 'Administrador del sistema', 'SYSTEM'),
       ('ROLE_USER',  'Usuario estandar',          'SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;
