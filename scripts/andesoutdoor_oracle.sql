-- =====================================================================
-- Andes Outdoor - Base de datos (Oracle 19c o superior)
-- Crea las tablas y los datos iniciales en el esquema actual.
-- Patrón de tabla única para los arriendos: las columnas propias de cada
-- tipo de equipo quedan en NULL cuando no corresponden.
-- Ejecuta el script completo (en SQL Developer: F5).
-- =====================================================================

BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE arriendo CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE cliente CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE estado_arriendo CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/
BEGIN
    EXECUTE IMMEDIATE 'DROP TABLE tipo_equipo CASCADE CONSTRAINTS';
EXCEPTION WHEN OTHERS THEN IF SQLCODE != -942 THEN RAISE; END IF;
END;
/

CREATE TABLE tipo_equipo (
    id_tipo      NUMBER(2)     NOT NULL,
    descripcion  VARCHAR2(20)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

CREATE TABLE estado_arriendo (
    id_estado    NUMBER(2)     NOT NULL,
    descripcion  VARCHAR2(20)  NOT NULL,
    CONSTRAINT pk_estado_arriendo PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_arriendo_descripcion UNIQUE (descripcion)
);

CREATE TABLE cliente (
    rut              VARCHAR2(10)   NOT NULL,
    nombre_completo  VARCHAR2(100)  NOT NULL,
    telefono         CHAR(9)        NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (REGEXP_LIKE(telefono, '^[0-9]{9}$'))
);

CREATE TABLE arriendo (
    codigo               CHAR(8)       NOT NULL,
    id_tipo              NUMBER(2)     NOT NULL,
    marca                VARCHAR2(40)  NOT NULL,
    modelo               VARCHAR2(40)  NOT NULL,
    dias                 NUMBER(2)     NOT NULL,
    rut_cliente          VARCHAR2(10)  NOT NULL,
    id_estado            NUMBER(2)     NOT NULL,
    capacidad_personas   NUMBER(2)     NULL,
    temporada            VARCHAR2(20)  NULL,
    temperatura_confort  NUMBER(3)     NULL,
    relleno              VARCHAR2(20)  NULL,
    cantidad_quemadores  NUMBER(2)     NULL,
    combustible          VARCHAR2(20)  NULL,
    CONSTRAINT pk_arriendo PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_arriendo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT fk_arriendo_estado FOREIGN KEY (id_estado) REFERENCES estado_arriendo (id_estado),
    CONSTRAINT ck_arriendo_codigo CHECK (REGEXP_LIKE(codigo, '^(CAR|SAC|COC)-[0-9]{4}$')),
    CONSTRAINT ck_arriendo_dias CHECK (dias BETWEEN 1 AND 30),
    CONSTRAINT ck_arriendo_capacidad CHECK (capacidad_personas BETWEEN 1 AND 8),
    CONSTRAINT ck_arriendo_temporada CHECK (temporada IN ('VERANO', 'TRES_ESTACIONES', 'INVIERNO')),
    CONSTRAINT ck_arriendo_confort CHECK (temperatura_confort BETWEEN -25 AND 15),
    CONSTRAINT ck_arriendo_relleno CHECK (relleno IN ('PLUMA', 'SINTETICO')),
    CONSTRAINT ck_arriendo_quemadores CHECK (cantidad_quemadores BETWEEN 1 AND 4),
    CONSTRAINT ck_arriendo_combustible CHECK (combustible IN ('GAS', 'BENCINA', 'ALCOHOL'))
);

INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Carpa');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'Saco de dormir');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (3, 'Cocinilla');

INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (1, 'Reservado');
INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (2, 'Retirado');
INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (3, 'Devuelto');
COMMIT;
