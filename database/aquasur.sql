-- AquaSur DSY1102 - MySQL 8.x
-- Script no destructivo: no elimina datos existentes.
CREATE DATABASE IF NOT EXISTS aquasur_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aquasur_db;

CREATE TABLE IF NOT EXISTS clientes (
    rut VARCHAR(10) NOT NULL,
    nombres VARCHAR(80) NOT NULL,
    apellidos VARCHAR(80) NOT NULL,
    telefono VARCHAR(25) NOT NULL,
    correo VARCHAR(150) NOT NULL,
    CONSTRAINT pk_clientes PRIMARY KEY (rut)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS ordenes (
    codigo VARCHAR(30) NOT NULL,
    rut_cliente VARCHAR(10) NOT NULL,
    fecha_ingreso DATE NOT NULL,
    tipo ENUM('PESO','SECO') NOT NULL,
    modalidad ENUM('NORMAL','EXPRES') NOT NULL,
    estado ENUM('PENDIENTE','ENTREGADA') NOT NULL DEFAULT 'PENDIENTE',
    CONSTRAINT pk_ordenes PRIMARY KEY (codigo),
    CONSTRAINT fk_orden_cliente FOREIGN KEY (rut_cliente)
        REFERENCES clientes(rut) ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lavado_peso (
    codigo VARCHAR(30) NOT NULL,
    peso_kg DECIMAL(18,6) NOT NULL,
    CONSTRAINT pk_lavado_peso PRIMARY KEY (codigo),
    CONSTRAINT fk_peso_orden FOREIGN KEY (codigo)
        REFERENCES ordenes(codigo) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT ck_peso CHECK (peso_kg >= 1)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lavado_seco (
    codigo VARCHAR(30) NOT NULL,
    categoria ENUM('CAMISA','PANTALON','CHAQUETA','ABRIGO') NOT NULL,
    cantidad INT NOT NULL,
    CONSTRAINT pk_lavado_seco PRIMARY KEY (codigo),
    CONSTRAINT fk_seco_orden FOREIGN KEY (codigo)
        REFERENCES ordenes(codigo) ON UPDATE RESTRICT ON DELETE CASCADE,
    CONSTRAINT ck_cantidad CHECK (cantidad > 0)
) ENGINE=InnoDB;
