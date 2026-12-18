-- =====================================================================
-- Catalogo geografico: pais, departamento y ciudad (distrito).
-- Sintaxis MySQL.
--
-- Si ya corriste la version anterior de este archivo y fallo a mitad de
-- camino, ver limpieza_antes_de_reintentar.sql: MySQL hace commit
-- implicito en cada DDL, asi que la tabla pais quedo creada y Flyway
-- dejo una fila fallida en flyway_schema_history.
-- =====================================================================

CREATE TABLE pais (
    id_pais     INT          NOT NULL,
    descripcion VARCHAR(100) NOT NULL,
    gentilicio  VARCHAR(100) NULL COMMENT 'PARAGUAYA, ARGENTINA, BRASILENA',
    CONSTRAINT pk_pais PRIMARY KEY (id_pais)
) ENGINE=InnoDB COMMENT='Catalogo de paises. Se carga por migracion, no por ABM.';


CREATE TABLE departamento (
    id_departamento     INT          NOT NULL,
    descripcion         VARCHAR(100) NOT NULL,
    id_pais             INT          NOT NULL,
    codigo_departamento VARCHAR(10)  NULL COMMENT 'Codigo que transmiten los equipos psicofisicos',
    codigo_dgeec_ine    VARCHAR(10)  NULL COMMENT 'Codigo del catalogo estadistico oficial DGEEC/INE',
    CONSTRAINT pk_departamento PRIMARY KEY (id_departamento),
    CONSTRAINT fk_departamento_pais FOREIGN KEY (id_pais)
        REFERENCES pais (id_pais)
) ENGINE=InnoDB COMMENT='Departamentos. El codigo solo es unico dentro del pais.';

-- El codigo solo es unico dentro del pais. Sin este indice la busqueda por
-- codigo que hace el validador podria devolver mas de una fila.
--
-- Ademas cubre la FK: al tener id_pais como primera columna, MySQL lo usa
-- para el foreign key y no crea un indice aparte. Por eso no hace falta un
-- indice suelto sobre id_pais.
CREATE UNIQUE INDEX uk_departamento_codigo
    ON departamento (id_pais, codigo_departamento);

CREATE UNIQUE INDEX uk_departamento_dgeec
    ON departamento (id_pais, codigo_dgeec_ine);


CREATE TABLE ciudad (
    id_ciudad        INT          NOT NULL,
    descripcion      VARCHAR(100) NOT NULL,
    id_departamento  INT          NOT NULL,
    codigo_ciudad    VARCHAR(10)  NULL COMMENT 'Codigo de distrito que transmiten los equipos',
    codigo_dgeec_ine VARCHAR(10)  NULL COMMENT 'Codigo del catalogo estadistico oficial DGEEC/INE',
    CONSTRAINT pk_ciudad PRIMARY KEY (id_ciudad),
    CONSTRAINT fk_ciudad_departamento FOREIGN KEY (id_departamento)
        REFERENCES departamento (id_departamento)
) ENGINE=InnoDB COMMENT='Ciudad = distrito en la nomenclatura DGEEC/INE.';

-- Mismo motivo que en departamento, y tambien cubre la FK.
CREATE UNIQUE INDEX uk_ciudad_codigo
    ON ciudad (id_departamento, codigo_ciudad);

-- Este si hace falta suelto: lo usa el validador para distinguir
-- "el distrito no existe" de "existe pero en otro departamento".
CREATE INDEX ix_ciudad_codigo ON ciudad (codigo_ciudad);


-- =====================================================================
-- Los codigos del domicilio del evaluado pasan a ser opcionales.
-- Antes eran NOT NULL en la tabla y @NotBlank en el DTO.
-- Los codigos de la ubicacion del equipo siguen siendo obligatorios.
--
-- MySQL exige repetir el tipo completo en MODIFY COLUMN; VARCHAR(10)
-- es lo que declara @Column(length = 10) en la entidad.
-- =====================================================================

ALTER TABLE resultado_aptitud_psicofisica
    MODIFY COLUMN codigo_departamento VARCHAR(10) NULL;

ALTER TABLE resultado_aptitud_psicofisica
    MODIFY COLUMN codigo_distrito VARCHAR(10) NULL;
