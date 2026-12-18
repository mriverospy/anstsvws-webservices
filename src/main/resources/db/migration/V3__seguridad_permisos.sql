-- =========================================================
-- V3: permisos por rol y marca de ultimo acceso
--     Completa el esquema de seguridad creado en V1.
-- =========================================================

-- ---------------------------------------------------------
-- Ultimo acceso del usuario (se actualiza en cada login)
-- MySQL no admite ADD COLUMN IF NOT EXISTS.
-- ---------------------------------------------------------
ALTER TABLE usuario
    ADD COLUMN fecha_ultimo_acceso DATETIME(6);

-- ---------------------------------------------------------
-- Permisos
-- El codigo es la autoridad que evalua @PreAuthorize:
--   hasAuthority('usuarios:ver')
-- Convencion: recurso:accion, en minusculas y sin tildes.
-- ---------------------------------------------------------
CREATE TABLE IF NOT EXISTS permiso (
    id                   BIGINT        NOT NULL AUTO_INCREMENT,
    codigo               VARCHAR(80)   NOT NULL,
    descripcion          VARCHAR(200)  NOT NULL,
    modulo               VARCHAR(50),
    estado               VARCHAR(20)   NOT NULL DEFAULT 'ACTIVO',
    fecha_creacion       DATETIME(6)   NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    usuario_creacion     VARCHAR(60),
    fecha_modificacion   DATETIME(6),
    usuario_modificacion VARCHAR(60),
    version              BIGINT        NOT NULL DEFAULT 0,

    PRIMARY KEY (id),
    CONSTRAINT uk_permiso_codigo UNIQUE (codigo),
    INDEX ix_permiso_modulo (modulo)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS rol_permiso (
    rol_id     BIGINT NOT NULL,
    permiso_id BIGINT NOT NULL,

    PRIMARY KEY (rol_id, permiso_id),
    INDEX ix_rol_permiso_rol (rol_id),
    CONSTRAINT fk_rol_permiso_rol FOREIGN KEY (rol_id)
        REFERENCES rol (id) ON DELETE CASCADE,
    CONSTRAINT fk_rol_permiso_permiso FOREIGN KEY (permiso_id)
        REFERENCES permiso (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------
-- Catalogo inicial de permisos
-- ---------------------------------------------------------
INSERT INTO permiso (codigo, descripcion, modulo, usuario_creacion) VALUES
    ('usuarios:ver',     'Consultar usuarios',            'usuarios', 'SYSTEM'),
    ('usuarios:crear',   'Dar de alta usuarios',          'usuarios', 'SYSTEM'),
    ('usuarios:editar',  'Modificar usuarios',            'usuarios', 'SYSTEM'),
    ('usuarios:anular',  'Dar de baja usuarios',          'usuarios', 'SYSTEM'),
    ('roles:ver',        'Consultar roles',               'roles',    'SYSTEM'),
    ('roles:asignar',    'Asignar roles y permisos',      'roles',    'SYSTEM'),
    ('permisos:ver',     'Consultar permisos',            'permisos', 'SYSTEM'),
    ('auditoria:ver',    'Consultar la auditoria',        'auditoria','SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;

-- ---------------------------------------------------------
-- ROLE_ADMIN recibe todos los permisos
-- ---------------------------------------------------------
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
 CROSS JOIN permiso p
 WHERE r.codigo = 'ROLE_ADMIN'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ROLE_USER solo consulta
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo IN ('usuarios:ver', 'roles:ver')
 WHERE r.codigo = 'ROLE_USER'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ---------------------------------------------------------
-- Usuario administrador inicial
-- Clave: lcardozo123  (hash BCrypt, cost 10)
-- CAMBIAR LA CLAVE EN EL PRIMER INGRESO. En produccion conviene
-- crear el usuario a mano y borrar este bloque de la migracion.
-- ---------------------------------------------------------
INSERT INTO usuario (username, password, nombre, apellido, email, estado, usuario_creacion)
VALUES ('admin',
        '$10$rm8.8SeNvKmR8P9cMfQg5OFimRTIl5VwGgqsCMx9.SrNBXHV1qDgW',
        'Administrador', 'del Sistema', 'admin@mitic.gov.py', 'ACTIVO', 'SYSTEM')
ON DUPLICATE KEY UPDATE username = username;

INSERT INTO usuario_rol (usuario_id, rol_id)
SELECT u.id, r.id
  FROM usuario u
  JOIN rol r ON r.codigo = 'ROLE_ADMIN'
 WHERE u.username = 'admin'
ON DUPLICATE KEY UPDATE usuario_id = usuario_id;
