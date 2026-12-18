-- =====================================================================
-- Carga inicial del catalogo geografico.
--
-- Va en un archivo aparte del DDL a proposito: la carga se regenera desde
-- el archivo oficial cada vez que el catalogo cambia, y conviene poder
-- reemplazarla sin volver a tocar la estructura.
--
-- ATENCION: verificar los codigos contra el archivo oficial de la DGEEC/INE
-- antes de subir esto a produccion. Los codigos de abajo siguen la
-- numeracion estadistica habitual (Asuncion 00 ... Alto Paraguay 17), pero
-- el codigo que efectivamente transmiten los equipos homologados lo define
-- la ANTSV y puede no coincidir: esa es justamente la razon por la que
-- codigo_departamento y codigo_dgeec_ine son dos columnas distintas.
-- =====================================================================

INSERT INTO pais (id_pais, descripcion, gentilicio) VALUES
    (1, 'PARAGUAY', 'PARAGUAYA');


-- El id_departamento es el propio codigo numerico, para no arrastrar dos
-- numeraciones paralelas. Asuncion es el 0.
INSERT INTO departamento (id_departamento, descripcion, id_pais, codigo_departamento, codigo_dgeec_ine) VALUES
    ( 0, 'ASUNCION',          1, '00',  '00'),
    ( 1, 'CONCEPCION',        1, '01',  '01'),
    ( 2, 'SAN PEDRO',         1, '02',  '02'),
    ( 3, 'CORDILLERA',        1, '03',  '03'),
    ( 4, 'GUAIRA',            1, '04',  '04'),
    ( 5, 'CAAGUAZU',          1, '05',  '05'),
    ( 6, 'CAAZAPA',           1, '06',  '06'),
    ( 7, 'ITAPUA',            1, '07',  '07'),
    ( 8, 'MISIONES',          1, '08',  '08'),
    ( 9, 'PARAGUARI',         1, '09',  '09'),
    (10, 'ALTO PARANA',       1, '10', '10'),
    (11, 'CENTRAL',           1, '11', '11'),
    (12, 'NEEMBUCU',          1, '12', '12'),
    (13, 'AMAMBAY',           1, '13', '13'),
    (14, 'CANINDEYU',         1, '14', '14'),
    (15, 'PRESIDENTE HAYES',  1, '15', '15'),
    (16, 'BOQUERON',          1, '16', '16'),
    (17, 'ALTO PARAGUAY',     1, '17', '17');


-- =====================================================================
-- DISTRITOS (tabla ciudad)
--
-- Deliberadamente vacio. Son mas de 250 distritos y sus codigos no se
-- inventan: hay que generarlos desde el archivo oficial de la DGEEC/INE.
-- Inventar una parte seria peor que no cargar nada, porque el validador
-- rechazaria como invalidos distritos que si existen.
--
-- Hasta que esta tabla tenga datos, UbicacionValidacionService corta toda
-- transmision con el mensaje "El catalogo de departamentos y distritos no
-- esta cargado en el servidor": es intencional, para que la falta de
-- catalogo se note en vez de pasar desapercibida.
--
-- Formato esperado (ejemplo con Central, id 11):
--
-- INSERT INTO ciudad (id_ciudad, descripcion, id_departamento, codigo_ciudad, codigo_dgeec_ine) VALUES
--     (1101, 'AREGUA',   11, '1101', '1101'),
--     (1102, 'CAPIATA',  11, '1102', '1102');
-- =====================================================================
