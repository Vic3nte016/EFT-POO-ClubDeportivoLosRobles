CREATE DATABASE IF NOT EXISTS club_robles CHARACTER SET utf8mb4;
USE club_robles;

CREATE TABLE IF NOT EXISTS socio (
    rut VARCHAR(10) PRIMARY KEY,
    nombre_completo VARCHAR(120) NOT NULL,
    telefono CHAR(9) NOT NULL,
    CHECK (telefono REGEXP '^[0-9]{9}$')
);

CREATE TABLE IF NOT EXISTS inscripcion (
    codigo CHAR(12) PRIMARY KEY,
    socio_rut VARCHAR(10) NOT NULL,
    categoria ENUM('Juvenil', 'Adulto', 'Senior') NOT NULL,
    dia ENUM('Lunes', 'Martes', 'Miercoles', 'Jueves', 'Viernes', 'Sabado') NOT NULL,
    estado ENUM('Postulada', 'Inscrita', 'Activa', 'Retirada') NOT NULL DEFAULT 'Postulada',
    FOREIGN KEY (socio_rut) REFERENCES socio (rut)
);

CREATE TABLE IF NOT EXISTS futbol (
    codigo CHAR(12) PRIMARY KEY,
    posicion ENUM('Arquero', 'Defensa', 'Mediocampista', 'Delantero') NOT NULL,
    talla ENUM('S', 'M', 'L', 'XL') NOT NULL,
    FOREIGN KEY (codigo) REFERENCES inscripcion (codigo) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS natacion (
    codigo CHAR(12) PRIMARY KEY,
    nivel TINYINT UNSIGNED NOT NULL CHECK (nivel BETWEEN 1 AND 5),
    sesiones TINYINT UNSIGNED NOT NULL CHECK (sesiones BETWEEN 1 AND 5),
    FOREIGN KEY (codigo) REFERENCES inscripcion (codigo) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS tenis (
    codigo CHAR(12) PRIMARY KEY,
    clases TINYINT UNSIGNED NOT NULL CHECK (clases BETWEEN 1 AND 8),
    raqueta BOOLEAN NOT NULL CHECK (raqueta IN (0, 1)),
    FOREIGN KEY (codigo) REFERENCES inscripcion (codigo) ON DELETE CASCADE
);
