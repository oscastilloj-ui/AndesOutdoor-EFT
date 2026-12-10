-- =====================================================================
-- Andes Outdoor - Base de datos (MySQL 8)
-- Crea la base de datos andes_outdoor, sus tablas y los datos iniciales.
-- Patrón de tabla única para los arriendos: las columnas propias de cada
-- tipo de equipo quedan en NULL cuando no corresponden.
-- =====================================================================

DROP DATABASE IF EXISTS andes_outdoor;
CREATE DATABASE andes_outdoor CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE andes_outdoor;

-- Catálogo de tipos de equipo
CREATE TABLE tipo_equipo (
    id_tipo      INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_tipo_equipo PRIMARY KEY (id_tipo),
    CONSTRAINT uq_tipo_equipo_descripcion UNIQUE (descripcion)
);

-- Catálogo de estados, en el orden en que se recorren
CREATE TABLE estado_arriendo (
    id_estado    INT          NOT NULL,
    descripcion  VARCHAR(20)  NOT NULL,
    CONSTRAINT pk_estado_arriendo PRIMARY KEY (id_estado),
    CONSTRAINT uq_estado_arriendo_descripcion UNIQUE (descripcion)
);

-- Clientes (un cliente puede tener varios arriendos)
CREATE TABLE cliente (
    rut              VARCHAR(10)   NOT NULL,
    nombre_completo  VARCHAR(100)  NOT NULL,
    telefono         CHAR(9)       NOT NULL,
    CONSTRAINT pk_cliente PRIMARY KEY (rut),
    CONSTRAINT ck_cliente_telefono CHECK (telefono REGEXP '^[0-9]{9}$')
);

-- Arriendos.
-- capacidad_personas y temporada: solo carpas.
-- temperatura_confort y relleno: solo sacos de dormir.
-- cantidad_quemadores y combustible: solo cocinillas.
CREATE TABLE arriendo (
    codigo               CHAR(8)      NOT NULL,
    id_tipo              INT          NOT NULL,
    marca                VARCHAR(40)  NOT NULL,
    modelo               VARCHAR(40)  NOT NULL,
    dias                 INT          NOT NULL,
    rut_cliente          VARCHAR(10)  NOT NULL,
    id_estado            INT          NOT NULL,
    capacidad_personas   INT          NULL,
    temporada            VARCHAR(20)  NULL,
    temperatura_confort  INT          NULL,
    relleno              VARCHAR(20)  NULL,
    cantidad_quemadores  INT          NULL,
    combustible          VARCHAR(20)  NULL,
    CONSTRAINT pk_arriendo PRIMARY KEY (codigo),
    CONSTRAINT fk_arriendo_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_equipo (id_tipo),
    CONSTRAINT fk_arriendo_cliente FOREIGN KEY (rut_cliente) REFERENCES cliente (rut),
    CONSTRAINT fk_arriendo_estado FOREIGN KEY (id_estado) REFERENCES estado_arriendo (id_estado),
    CONSTRAINT ck_arriendo_codigo CHECK (codigo REGEXP '^(CAR|SAC|COC)-[0-9]{4}$'),
    CONSTRAINT ck_arriendo_dias CHECK (dias BETWEEN 1 AND 30),
    CONSTRAINT ck_arriendo_capacidad CHECK (capacidad_personas BETWEEN 1 AND 8),
    CONSTRAINT ck_arriendo_temporada CHECK (temporada IN ('VERANO', 'TRES_ESTACIONES', 'INVIERNO')),
    CONSTRAINT ck_arriendo_confort CHECK (temperatura_confort BETWEEN -25 AND 15),
    CONSTRAINT ck_arriendo_relleno CHECK (relleno IN ('PLUMA', 'SINTETICO')),
    CONSTRAINT ck_arriendo_quemadores CHECK (cantidad_quemadores BETWEEN 1 AND 4),
    CONSTRAINT ck_arriendo_combustible CHECK (combustible IN ('GAS', 'BENCINA', 'ALCOHOL'))
);

-- Datos iniciales
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (1, 'Carpa');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (2, 'Saco de dormir');
INSERT INTO tipo_equipo (id_tipo, descripcion) VALUES (3, 'Cocinilla');

INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (1, 'Reservado');
INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (2, 'Retirado');
INSERT INTO estado_arriendo (id_estado, descripcion) VALUES (3, 'Devuelto');
