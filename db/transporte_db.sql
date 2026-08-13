-- Sistema de Gestion de Transporte
-- Script de creacion de base de datos e importacion via phpMyAdmin

CREATE DATABASE IF NOT EXISTS transporte_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE transporte_db;


CREATE TABLE usuario (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nombre VARCHAR(100) NOT NULL,
    rol VARCHAR(20) NOT NULL DEFAULT 'ADMIN',
    activo TINYINT(1) NOT NULL DEFAULT 1
);


INSERT INTO usuario (username, password, nombre, rol) VALUES
('admin', 'admin123', 'Administrador', 'ADMIN');


CREATE TABLE vehiculo (
    id INT AUTO_INCREMENT PRIMARY KEY,
    placa VARCHAR(15) NOT NULL UNIQUE,
    tipo VARCHAR(20) NOT NULL DEFAULT 'BUS',
    marca VARCHAR(50) NOT NULL,
    modelo VARCHAR(50) NOT NULL,
    anio INT,
    capacidad INT,
    elegible TINYINT(1) NOT NULL DEFAULT 1,
    conductor_id INT NULL,
    estado VARCHAR(20) NOT NULL DEFAULT 'DISPONIBLE',
    activo TINYINT(1) NOT NULL DEFAULT 1
);


CREATE TABLE conductor (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    licencia VARCHAR(30) NOT NULL UNIQUE,
    tipo_licencia VARCHAR(80) NOT NULL DEFAULT 'Tipo 4 - Transporte de Pasajeros/Publico',
    telefono VARCHAR(20),
    estado VARCHAR(20) NOT NULL DEFAULT 'ACTIVO',
    activo TINYINT(1) NOT NULL DEFAULT 1
);

ALTER TABLE vehiculo
    ADD CONSTRAINT fk_vehiculo_conductor FOREIGN KEY (conductor_id) REFERENCES conductor(id);


CREATE TABLE ruta (
    id INT AUTO_INCREMENT PRIMARY KEY,
    origen VARCHAR(100) NOT NULL,
    destino VARCHAR(100) NOT NULL,
    distancia_km DOUBLE,
    vehiculo_id INT,
    conductor_id INT,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_ruta_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id),
    CONSTRAINT fk_ruta_conductor FOREIGN KEY (conductor_id) REFERENCES conductor(id)
);


CREATE TABLE mantenimiento (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id INT NOT NULL,
    fecha DATE NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    costo DOUBLE NOT NULL DEFAULT 0,
    descripcion VARCHAR(255),
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_mant_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id)
);


CREATE TABLE combustible (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id INT NOT NULL,
    fecha DATE NOT NULL,
    litros DOUBLE NOT NULL,
    costo DOUBLE NOT NULL DEFAULT 0,
    activo TINYINT(1) NOT NULL DEFAULT 1,
    CONSTRAINT fk_comb_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id)
);


CREATE TABLE posicion_gps (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehiculo_id INT NOT NULL,
    latitud DOUBLE NOT NULL,
    longitud DOUBLE NOT NULL,
    fecha_hora DATETIME NOT NULL,
    CONSTRAINT fk_gps_vehiculo FOREIGN KEY (vehiculo_id) REFERENCES vehiculo(id)
);


INSERT INTO conductor (nombre, licencia, tipo_licencia, telefono, estado) VALUES
('Juan Perez', 'A12345678', 'Tipo 4 - Transporte de Pasajeros/Publico', '555-1010', 'ACTIVO'),
('Maria Lopez', 'B87654321', 'Tipo 4 - Transporte de Pasajeros/Publico', '555-2020', 'ACTIVO');

INSERT INTO vehiculo (placa, tipo, marca, modelo, anio, capacidad, elegible, conductor_id, estado) VALUES
('P123ABC', 'MICROBUS', 'Toyota', 'Hiace', 2020, 15, 1, 1, 'DISPONIBLE'),
('P456DEF', 'PANEL', 'Mercedes-Benz', 'Sprinter', 2021, 20, 1, 2, 'EN_RUTA'),
('P789GHI', 'BUS', 'Volvo', 'B270', 2019, 40, 1, NULL, 'MANTENIMIENTO');

INSERT INTO ruta (origen, destino, distancia_km, vehiculo_id, conductor_id) VALUES
('Ciudad Central', 'Zona Norte', 32.5, 1, 1),
('Ciudad Central', 'Zona Sur', 18.0, 2, 2);

INSERT INTO mantenimiento (vehiculo_id, fecha, tipo, costo, descripcion) VALUES
(3, '2026-07-15', 'Preventivo', 850.00, 'Cambio de aceite y frenos'),
(1, '2026-06-01', 'Correctivo', 320.00, 'Reparacion de suspension');

INSERT INTO combustible (vehiculo_id, fecha, litros, costo) VALUES
(1, '2026-08-01', 40.0, 180.00),
(2, '2026-08-03', 55.0, 247.50);

INSERT INTO posicion_gps (vehiculo_id, latitud, longitud, fecha_hora) VALUES
(1, 14.6349, -90.5069, '2026-08-10 08:00:00'),
(2, 14.6100, -90.5300, '2026-08-10 08:15:00');
