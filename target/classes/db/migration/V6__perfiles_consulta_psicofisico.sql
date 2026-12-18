-- =========================================================
-- V6: perfiles de consulta del modulo psicofisico
--
-- Los permisos ya existen desde V4:
--   psicofisico:ver        consultar resultados (RF: consulta de evaluados)
--   psicofisico:descargar  bajar PDF, fotografia y firmas
--   psicofisico:auditar    consultar el log de transmisiones (RF.OT7.6)
--
-- El alcance NO lo da el rol sino usuario.codigo_epsm:
--   con codigo_epsm  -> ve solo lo de su EPSM
--   sin codigo_epsm  -> ve todo (funcionario ANTSV)
-- Por eso una EPSM puede tener N cuentas con perfiles distintos.
--
-- Todo se resuelve por codigo (UNIQUE), nunca por id literal.
-- Tablas sin prefijo de esquema: la base la fija la URL de conexion.
-- =========================================================

-- ---------------------------------------------------------
-- Roles para el personal de las EPSM
-- ---------------------------------------------------------
INSERT INTO rol (codigo, descripcion, usuario_creacion) VALUES
    ('ROLE_EPSM_CONSULTA', 'Personal de EPSM: consulta los resultados transmitidos por su empresa', 'SYSTEM'),
    ('ROLE_EPSM_AUDITOR',  'Personal de EPSM: consulta el log de transmisiones de su empresa',      'SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;

-- ROLE_EPSM_CONSULTA: ver y descargar
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo IN ('psicofisico:ver', 'psicofisico:descargar')
 WHERE r.codigo = 'ROLE_EPSM_CONSULTA'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ROLE_EPSM_AUDITOR: log de transmisiones
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo = 'psicofisico:auditar'
 WHERE r.codigo = 'ROLE_EPSM_AUDITOR'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ---------------------------------------------------------
-- ROLE_USER (funcionario ANTSV): verificaciones periodicas
-- Quitar este bloque si ROLE_USER no representa a la ANTSV.
-- ---------------------------------------------------------
INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo IN ('psicofisico:ver', 'psicofisico:descargar', 'psicofisico:auditar')
 WHERE r.codigo = 'ROLE_USER'
ON DUPLICATE KEY UPDATE rol_id = rol_id;

-- ROLE_ADMIN ya tiene todo el modulo psicofisico desde V4.

-- ---------------------------------------------------------
-- Ejemplo (comentado): segunda cuenta de la misma EPSM con ambos perfiles
-- ---------------------------------------------------------
-- INSERT INTO usuario (username, password, nombre, apellido, email, codigo_epsm, estado, usuario_creacion)
-- VALUES ('consulta.sanlucas', '<hash BCrypt>', 'Consulta', 'San Lucas',
--         'consulta@sanlucas.prueba.py', 'EPSM-0012', 'ACTIVO', 'SYSTEM');
--
-- INSERT INTO usuario_rol (usuario_id, rol_id)
-- SELECT u.id, r.id
--   FROM usuario u
--   JOIN rol r ON r.codigo IN ('ROLE_EPSM_CONSULTA', 'ROLE_EPSM_AUDITOR')
--  WHERE u.username = 'consulta.sanlucas'
-- ON DUPLICATE KEY UPDATE usuario_id = usuario_id;

-- Verificacion
-- SELECT r.codigo AS rol, p.codigo AS permiso
--   FROM rol r
--   JOIN rol_permiso rp ON rp.rol_id = r.id
--   JOIN permiso p      ON p.id = rp.permiso_id
--  WHERE p.modulo = 'psicofisico'
--  ORDER BY r.codigo, p.codigo;
