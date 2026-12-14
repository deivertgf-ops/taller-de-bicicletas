CREATE DATABASE IF NOT EXISTS taller_ruedolibre;
USE taller_ruedolibre;

CREATE TABLE IF NOT EXISTS ciclistas (
                                         rut VARCHAR(12) PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    telefono VARCHAR(9) NOT NULL
    );

CREATE TABLE IF NOT EXISTS bicicletas (
                                          orden_trabajo VARCHAR(9) PRIMARY KEY,
    tipo VARCHAR(15) NOT NULL,
    marca VARCHAR(50) NOT NULL,
    aro INT NOT NULL,
    material_marco VARCHAR(20) NOT NULL,
    estado VARCHAR(30) NOT NULL,
    rut_ciclista VARCHAR(12) NOT NULL,
    tipo_freno VARCHAR(25) NULL,
    incluye_accesorios VARCHAR(5) NULL,
    tipo_suspension VARCHAR(20) NULL,
    cantidad_velocidades INT NULL,
    CONSTRAINT fk_bicicleta_ciclista FOREIGN KEY (rut_ciclista)
    REFERENCES ciclistas(rut)
    ON UPDATE CASCADE
    ON DELETE RESTRICT
    );