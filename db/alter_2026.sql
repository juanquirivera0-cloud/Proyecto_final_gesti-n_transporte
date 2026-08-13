-- Cambios de esquema para nuevas funcionalidades (2026)
USE transporte_db;

ALTER TABLE vehiculo
    ADD COLUMN tipo VARCHAR(20) NOT NULL DEFAULT 'BUS' AFTER placa,
    ADD COLUMN elegible TINYINT(1) NOT NULL DEFAULT 1 AFTER capacidad,
    ADD COLUMN conductor_id INT NULL AFTER elegible,
    ADD CONSTRAINT fk_vehiculo_conductor FOREIGN KEY (conductor_id) REFERENCES conductor(id);

ALTER TABLE conductor
    ADD COLUMN tipo_licencia VARCHAR(80) NOT NULL DEFAULT 'Tipo 4 - Transporte de Pasajeros/Publico' AFTER licencia;
