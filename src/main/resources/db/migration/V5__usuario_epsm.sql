-- =========================================================
-- V5: cuenta de servicio de una EPSM habilitada a transmitir (RF.OT7.4)
--
-- Ajustar antes de aplicar:
--   username, nombre, apellido, email, documento y codigo_epsm
--   La clave del ejemplo es 'lcardozo123' y debe cambiarse.
-- =========================================================

INSERT INTO usuario (
    username, password, nombre, apellido, email, documento, codigo_epsm, estado, usuario_creacion)
VALUES (
    'epsm.sanlucas',
    -- BCrypt cost 10 de 'lcardozo123' (cambiar fuera de testing)
    '$2a$10$rm8.8SeNvKmR8P9cMfQg5OFimRTIl5VwGgqsCMx9.SrNBXHV1qDgW',
    'Centro Medico',
    'San Lucas',
    'sistemas@sanlucas.prueba.py',
    '80012345-6',
    'EPSM-0012',
    'ACTIVO',
    'SYSTEM')
ON DUPLICATE KEY UPDATE username = username;

-- Vinculo con ROLE_EPSM.
-- Se resuelve el id por codigo y no con el literal 5: el id depende del orden en que
-- corrieron las migraciones en cada ambiente, y en dev, test y produccion puede no ser
-- el mismo numero. El codigo del rol si es estable porque tiene UNIQUE.
INSERT INTO usuario_rol (usuario_id, rol_id)
SELECT u.id, r.id
  FROM usuario u
  JOIN rol r ON r.codigo = 'ROLE_EPSM'
 WHERE u.username = 'epsm.sanlucas'
ON DUPLICATE KEY UPDATE usuario_id = usuario_id;

-- Verificacion: deberia devolver una fila con el rol y el permiso psicofisico:transmitir
-- SELECT u.username, u.codigo_epsm, r.id AS rol_id, r.codigo, p.codigo AS permiso
--   FROM usuario u
--   JOIN usuario_rol ur ON ur.usuario_id = u.id
--   JOIN rol r          ON r.id = ur.rol_id
--   LEFT JOIN rol_permiso rp ON rp.rol_id = r.id
--   LEFT JOIN permiso p      ON p.id = rp.permiso_id
--  WHERE u.username = 'epsm.sanlucas';
