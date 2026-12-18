-- =====================================================================
-- V9: catalogo de categorias de licencia + FK desde los resultados.
--
-- 1. Crea categoria_licencia y carga las 8 categorias vigentes.
-- 2. Da de alta como INACTIVOS los codigos que ya estan grabados en
--    resultado_aptitud_psicofisica y no son ninguno de los 8 (p. ej. 'B1'
--    de las pruebas). Sin esto el ALTER del paso 3 falla con los datos
--    existentes. Quedan con activo = 0: el historico sigue siendo valido,
--    pero el web service los rechaza en transmisiones nuevas.
-- 3. Agrega la FK resultado_aptitud_psicofisica.codigo_categoria_licencia
--    -> categoria_licencia.codigo.
--
-- Sintaxis MySQL. Una categoria no se borra ni se le cambia el codigo:
-- la FK (RESTRICT) lo impide mientras haya resultados que la usen. Para
-- dejar de aceptarla: UPDATE ... SET activo = 0, y despues
--   POST /api/v1/categorias-licencia/cache/refrescar
-- =====================================================================

-- ---------------------------------------------------------------------
-- 1. Tabla y carga inicial
-- ---------------------------------------------------------------------
-- codigo es VARCHAR(20), igual que la columna de resultados, para que
-- entren los codigos historicos del paso 2.
--
-- Sin CHARSET/COLLATE explicitos a proposito: la FK exige que las dos
-- columnas tengan el mismo charset y collation, y asi la tabla toma los
-- del esquema, igual que resultado_aptitud_psicofisica. Si esa tabla se
-- creo con otros, agregarlos aca (SHOW CREATE TABLE resultado_aptitud_psicofisica).
CREATE TABLE categoria_licencia (
    id_categoria_licencia INT          NOT NULL AUTO_INCREMENT,
    codigo                VARCHAR(20)  NOT NULL COMMENT 'Codigo que transmiten los equipos psicofisicos',
    descripcion           VARCHAR(100) NOT NULL,
    -- BIT(1) y no TINYINT(1): es el tipo que Hibernate 6 espera para un
    -- Boolean en MySQL; con ddl-auto=validate un TINYINT falla al arrancar.
    activo                BIT(1)       NOT NULL DEFAULT b'1'
                          COMMENT '1 = se acepta en transmisiones nuevas; 0 = dada de baja',
    CONSTRAINT pk_categoria_licencia PRIMARY KEY (id_categoria_licencia),
    CONSTRAINT uk_categoria_licencia_codigo UNIQUE (codigo)
) ENGINE = InnoDB
  COMMENT = 'Categorias de licencia de conducir (dato 11 del resultado psicofisico)';

INSERT INTO categoria_licencia (codigo, descripcion) VALUES
    ('MOT', 'Motociclista'),
    ('PAR', 'Particular'),
    ('PRB', 'Profesional B'),
    ('PBS', 'Profesional B Superior'),
    ('PRA', 'Profesional A'),
    ('PAS', 'Profesional A Superior'),
    ('PRC', 'Profesional C'),
    ('EXT', 'Extranjero');

-- ---------------------------------------------------------------------
-- 2. Codigos historicos fuera del catalogo -> inactivos
-- ---------------------------------------------------------------------
-- Se copian tal cual estan grabados para que la FK los encuentre. La
-- comparacion usa la collation de la columna: si es case-insensitive,
-- un 'par' historico ya queda cubierto por 'PAR' y no se duplica.
-- En una base sin resultados no inserta nada.
INSERT INTO categoria_licencia (codigo, descripcion, activo)
SELECT DISTINCT r.codigo_categoria_licencia,
       'Codigo historico sin catalogar',
       b'0'
  FROM resultado_aptitud_psicofisica r
 WHERE NOT EXISTS (SELECT 1
                     FROM categoria_licencia c
                    WHERE c.codigo = r.codigo_categoria_licencia);

-- ---------------------------------------------------------------------
-- 3. Foreign key
-- ---------------------------------------------------------------------
-- MySQL crea solo el indice sobre codigo_categoria_licencia si no existe.
-- RESTRICT en los dos sentidos: no se borra ni se renombra una categoria
-- que tenga resultados.
ALTER TABLE resultado_aptitud_psicofisica
    ADD CONSTRAINT fk_rap_categoria_licencia
        FOREIGN KEY (codigo_categoria_licencia)
        REFERENCES categoria_licencia (codigo)
        ON DELETE RESTRICT
        ON UPDATE RESTRICT;

-- ---------------------------------------------------------------------
-- Si esta migracion falla a la mitad: MySQL hace commit implicito en cada
-- DDL, asi que queda la tabla creada y una fila con success = 0 en
-- flyway_schema_history. Antes de reintentar, a mano:
--
--   ALTER TABLE resultado_aptitud_psicofisica DROP FOREIGN KEY fk_rap_categoria_licencia; -- si llego a crearse
--   DROP TABLE IF EXISTS categoria_licencia;
--   DELETE FROM flyway_schema_history WHERE version = '9' AND success = 0;
-- ---------------------------------------------------------------------
