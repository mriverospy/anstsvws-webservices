-- Permisos del ABM de usuarios. V3 los crea en instalaciones nuevas; esta
-- migracion tambien repara instalaciones existentes sin modificar su historial.
INSERT INTO permiso (codigo, descripcion, modulo, usuario_creacion) VALUES
    ('usuarios:ver',    'Consultar usuarios',       'usuarios', 'SYSTEM'),
    ('usuarios:crear',  'Dar de alta usuarios',     'usuarios', 'SYSTEM'),
    ('usuarios:editar', 'Modificar usuarios',       'usuarios', 'SYSTEM'),
    ('usuarios:anular', 'Dar de baja usuarios',     'usuarios', 'SYSTEM'),
    ('roles:ver',       'Consultar roles',          'roles',    'SYSTEM'),
    ('roles:asignar',   'Asignar roles y permisos', 'roles',    'SYSTEM')
ON DUPLICATE KEY UPDATE codigo = codigo;

INSERT INTO rol_permiso (rol_id, permiso_id)
SELECT r.id, p.id
  FROM rol r
  JOIN permiso p ON p.codigo IN ('usuarios:ver', 'usuarios:crear', 'usuarios:editar',
                                  'usuarios:anular', 'roles:ver', 'roles:asignar')
 WHERE r.codigo = 'ROLE_ADMIN'
ON DUPLICATE KEY UPDATE rol_id = rol_id;
