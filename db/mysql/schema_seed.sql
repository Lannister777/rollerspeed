-- ============================================================
-- Script SQL para Roller Speed
-- Base de datos: rollerspeed
-- Motor: MySQL 8.0+ / MariaDB 10.3+
-- ============================================================

-- Crear base de datos si no existe
CREATE DATABASE IF NOT EXISTS rollerspeed 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE rollerspeed;

-- ============================================================
-- ELIMINAR TABLAS EXISTENTES (si es necesario)
-- ============================================================
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS asistencia;
DROP TABLE IF EXISTS inscripciones;
DROP TABLE IF EXISTS pagos;
DROP TABLE IF EXISTS clases;
DROP TABLE IF EXISTS eventos;
DROP TABLE IF EXISTS servicios;
DROP TABLE IF EXISTS alumnos;
DROP TABLE IF EXISTS instructores;

SET FOREIGN_KEY_CHECKS = 1;

-- ============================================================
-- CREAR TABLAS
-- ============================================================

-- Tabla: alumnos
CREATE TABLE alumnos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    fecha_nacimiento DATE NULL,
    genero ENUM('M', 'F', 'O') NULL,
    email VARCHAR(150) UNIQUE,
    telefono VARCHAR(30) NULL,
    fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_email (email),
    INDEX idx_apellidos (apellidos, nombres)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: instructores
CREATE TABLE instructores (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE,
    telefono VARCHAR(30) NULL,
    fecha_contratacion DATE NULL,
    INDEX idx_email (email),
    INDEX idx_apellidos (apellidos, nombres)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: clases
CREATE TABLE clases (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    nivel ENUM('Principiante', 'Intermedio', 'Avanzado') NOT NULL,
    horario VARCHAR(120) NOT NULL,
    cupo INT NOT NULL DEFAULT 20,
    instructor_id BIGINT NULL,
    INDEX idx_nivel (nivel),
    INDEX idx_instructor (instructor_id),
    CONSTRAINT fk_clase_instructor FOREIGN KEY (instructor_id) 
        REFERENCES instructores(id) 
        ON UPDATE CASCADE 
        ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: inscripciones
CREATE TABLE inscripciones (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alumno_id BIGINT NOT NULL,
    clase_id BIGINT NOT NULL,
    fecha_inscripcion DATE NOT NULL DEFAULT (CURRENT_DATE),
    estado ENUM('ACTIVA', 'PENDIENTE', 'CANCELADA') NOT NULL DEFAULT 'ACTIVA',
    INDEX idx_alumno (alumno_id),
    INDEX idx_clase (clase_id),
    INDEX idx_estado (estado),
    CONSTRAINT fk_ins_alumno FOREIGN KEY (alumno_id) 
        REFERENCES alumnos(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE,
    CONSTRAINT fk_ins_clase FOREIGN KEY (clase_id) 
        REFERENCES clases(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE,
    UNIQUE KEY uk_alumno_clase (alumno_id, clase_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: pagos
CREATE TABLE pagos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    alumno_id BIGINT NOT NULL,
    monto DECIMAL(12, 2) NOT NULL,
    metodo ENUM('EFECTIVO', 'TRANSFERENCIA', 'TARJETA', 'NEQUI', 'DAVIPLATA') NOT NULL,
    fecha_pago TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado ENUM('APLICADO', 'PENDIENTE', 'RECHAZADO') NOT NULL DEFAULT 'PENDIENTE',
    referencia VARCHAR(120) NULL,
    INDEX idx_alumno (alumno_id),
    INDEX idx_fecha (fecha_pago),
    INDEX idx_estado (estado),
    CONSTRAINT fk_pago_alumno FOREIGN KEY (alumno_id) 
        REFERENCES alumnos(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: asistencia
CREATE TABLE asistencia (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clase_id BIGINT NOT NULL,
    alumno_id BIGINT NOT NULL,
    fecha DATE NOT NULL,
    presente BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_clase (clase_id),
    INDEX idx_alumno (alumno_id),
    INDEX idx_fecha (fecha),
    CONSTRAINT fk_asist_clase FOREIGN KEY (clase_id) 
        REFERENCES clases(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE,
    CONSTRAINT fk_asist_alumno FOREIGN KEY (alumno_id) 
        REFERENCES alumnos(id) 
        ON UPDATE CASCADE 
        ON DELETE CASCADE,
    UNIQUE KEY uk_clase_alumno_fecha (clase_id, alumno_id, fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: eventos
CREATE TABLE eventos (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    titulo VARCHAR(150) NOT NULL,
    fecha DATE NOT NULL,
    lugar VARCHAR(150) NULL,
    descripcion TEXT NULL,
    INDEX idx_fecha (fecha)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Tabla: servicios
CREATE TABLE servicios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nombre VARCHAR(120) NOT NULL,
    descripcion TEXT NULL,
    precio DECIMAL(12, 2) NOT NULL,
    INDEX idx_nombre (nombre)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ============================================================
-- INSERTAR DATOS DE EJEMPLO
-- ============================================================

-- Instructores
INSERT INTO instructores (nombres, apellidos, email, telefono, fecha_contratacion) VALUES
('Carlos', 'Rodríguez', 'carlos.rodriguez@rollerspeed.com', '3001111111', '2020-01-15'),
('María', 'González', 'maria.gonzalez@rollerspeed.com', '3002222222', '2021-03-20'),
('Juan', 'Pérez', 'juan.perez@rollerspeed.com', '3003333333', '2022-06-10'),
('Ana', 'Martínez', 'ana.martinez@rollerspeed.com', '3004444444', '2023-01-05');

-- Alumnos
INSERT INTO alumnos (nombres, apellidos, fecha_nacimiento, genero, email, telefono) VALUES
('Sofía', 'Hernández', '2010-05-12', 'F', 'sofia.hernandez@example.com', '3011111111'),
('Diego', 'Torres', '2009-09-23', 'M', 'diego.torres@example.com', '3022222222'),
('Valentina', 'Rivas', '2012-03-08', 'F', 'valentina.rivas@example.com', '3033333333'),
('Santiago', 'López', '2011-12-19', 'M', 'santiago.lopez@example.com', '3044444444'),
('Isabella', 'Ramírez', '2010-07-01', 'F', 'isabella.ramirez@example.com', '3055555555'),
('Mateo', 'García', '2009-11-15', 'M', 'mateo.garcia@example.com', '3066666666'),
('Camila', 'Vargas', '2011-04-22', 'F', 'camila.vargas@example.com', '3077777777'),
('Nicolás', 'Morales', '2010-08-30', 'M', 'nicolas.morales@example.com', '3088888888');

-- Clases
INSERT INTO clases (nombre, nivel, horario, cupo, instructor_id) VALUES
('Iniciación al Patinaje', 'Principiante', 'Lunes y Miércoles 4:00 PM - 5:00 PM', 20, 1),
('Técnica Intermedia', 'Intermedio', 'Martes y Jueves 5:00 PM - 6:30 PM', 15, 2),
('Alto Rendimiento', 'Avanzado', 'Sábados 8:00 AM - 10:00 AM', 12, 3),
('Patinaje Infantil', 'Principiante', 'Sábados 10:00 AM - 11:00 AM', 18, 4),
('Velocidad y Resistencia', 'Intermedio', 'Lunes, Miércoles y Viernes 6:00 PM - 7:30 PM', 15, 1);

-- Inscripciones
INSERT INTO inscripciones (alumno_id, clase_id, fecha_inscripcion, estado) VALUES
(1, 1, CURDATE(), 'ACTIVA'),
(2, 1, CURDATE(), 'ACTIVA'),
(3, 2, CURDATE(), 'ACTIVA'),
(4, 3, CURDATE(), 'ACTIVA'),
(5, 2, CURDATE(), 'ACTIVA'),
(6, 1, CURDATE(), 'ACTIVA'),
(7, 4, CURDATE(), 'ACTIVA'),
(8, 5, CURDATE(), 'PENDIENTE'),
(1, 2, DATE_SUB(CURDATE(), INTERVAL 30 DAY), 'ACTIVA'),
(2, 5, DATE_SUB(CURDATE(), INTERVAL 15 DAY), 'ACTIVA');

-- Pagos
INSERT INTO pagos (alumno_id, monto, metodo, fecha_pago, estado, referencia) VALUES
(1, 120000.00, 'EFECTIVO', NOW(), 'APLICADO', 'EF-2025-001'),
(2, 120000.00, 'TRANSFERENCIA', NOW(), 'APLICADO', 'TR-2025-002'),
(3, 150000.00, 'TARJETA', NOW(), 'APLICADO', 'TJ-2025-003'),
(4, 180000.00, 'NEQUI', NOW(), 'APLICADO', 'NQ-2025-004'),
(5, 150000.00, 'EFECTIVO', NOW(), 'APLICADO', 'EF-2025-005'),
(6, 120000.00, 'DAVIPLATA', NOW(), 'PENDIENTE', 'DV-2025-006'),
(7, 120000.00, 'TRANSFERENCIA', DATE_SUB(NOW(), INTERVAL 5 DAY), 'APLICADO', 'TR-2025-007'),
(8, 150000.00, 'TARJETA', DATE_SUB(NOW(), INTERVAL 3 DAY), 'PENDIENTE', 'TJ-2025-008');

-- Asistencia (últimas 2 semanas)
INSERT INTO asistencia (clase_id, alumno_id, fecha, presente) VALUES
-- Clase 1 (Lunes y Miércoles)
(1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), TRUE),
(1, 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), TRUE),
(1, 6, DATE_SUB(CURDATE(), INTERVAL 1 DAY), FALSE),
(1, 1, DATE_SUB(CURDATE(), INTERVAL 3 DAY), TRUE),
(1, 2, DATE_SUB(CURDATE(), INTERVAL 3 DAY), TRUE),
(1, 6, DATE_SUB(CURDATE(), INTERVAL 3 DAY), TRUE),
-- Clase 2 (Martes y Jueves)
(2, 3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE),
(2, 5, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE),
(2, 1, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE),
(2, 3, DATE_SUB(CURDATE(), INTERVAL 4 DAY), TRUE),
(2, 5, DATE_SUB(CURDATE(), INTERVAL 4 DAY), FALSE),
(2, 1, DATE_SUB(CURDATE(), INTERVAL 4 DAY), TRUE),
-- Clase 3 (Sábados)
(3, 4, DATE_SUB(CURDATE(), INTERVAL 5 DAY), TRUE),
(3, 4, DATE_SUB(CURDATE(), INTERVAL 12 DAY), TRUE),
-- Clase 4 (Sábados)
(4, 7, DATE_SUB(CURDATE(), INTERVAL 5 DAY), TRUE);

-- Eventos
INSERT INTO eventos (titulo, fecha, lugar, descripcion) VALUES
('Competencia Regional de Patinaje', DATE_ADD(CURDATE(), INTERVAL 30 DAY), 'Coliseo de Santa Marta', 'Competencia regional donde participarán nuestros mejores alumnos. Inscripciones abiertas hasta el día del evento.'),
('Clínica de Técnica Avanzada', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'Pista Principal', 'Clínica especializada en técnicas avanzadas de patinaje. Dirigida a alumnos de nivel intermedio y avanzado.'),
('Día de la Familia', DATE_ADD(CURDATE(), INTERVAL 45 DAY), 'Instalaciones Roller Speed', 'Evento familiar donde padres e hijos pueden patinar juntos. Habrá actividades, concursos y premios.'),
('Maratón de Patinaje', DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'Malecón de Santa Marta', 'Maratón de 5km y 10km. Abierto a toda la comunidad. Inscripciones con descuento para alumnos activos.'),
('Exhibición de Fin de Año', DATE_ADD(CURDATE(), INTERVAL 90 DAY), 'Coliseo de Santa Marta', 'Gran exhibición donde nuestros alumnos mostrarán todo lo aprendido durante el año. Invitados especiales.');

-- Servicios
INSERT INTO servicios (nombre, descripcion, precio) VALUES
('Clases para Principiantes', 'Aprendizaje básico de equilibrio, frenado y giro. Incluye 8 clases mensuales de 1 hora cada una.', 120000.00),
('Entrenamiento Intermedio', 'Perfeccionamiento de técnica, velocidad y resistencia. Incluye 8 clases mensuales de 1.5 horas cada una.', 150000.00),
('Alto Rendimiento', 'Preparación para competencias. Entrenamiento intensivo. Incluye 4 clases mensuales de 2 horas cada una.', 180000.00),
('Patinaje Infantil', 'Clases especializadas para niños de 5 a 10 años. Metodología lúdica y segura. Incluye 8 clases mensuales de 1 hora.', 100000.00),
('Clínica de Técnica', 'Taller intensivo de un día sobre técnicas específicas. Duración: 4 horas.', 50000.00),
('Alquiler de Equipos', 'Alquiler de patines y protecciones por sesión.', 15000.00),
('Preparación Física', 'Entrenamiento complementario de fuerza y resistencia. Incluye 8 sesiones mensuales.', 80000.00);

-- ============================================================
-- CONSULTAS ÚTILES
-- ============================================================

-- Ver todos los alumnos con sus clases inscritas
-- SELECT a.id, a.nombres, a.apellidos, c.nombre as clase, i.estado
-- FROM alumnos a
-- LEFT JOIN inscripciones i ON a.id = i.alumno_id
-- LEFT JOIN clases c ON i.clase_id = c.id
-- ORDER BY a.apellidos, a.nombres;

-- Ver pagos pendientes
-- SELECT p.*, a.nombres, a.apellidos
-- FROM pagos p
-- JOIN alumnos a ON p.alumno_id = a.id
-- WHERE p.estado = 'PENDIENTE'
-- ORDER BY p.fecha_pago DESC;

-- Ver asistencia por clase
-- SELECT c.nombre as clase, a.nombres, a.apellidos, asis.fecha, asis.presente
-- FROM asistencia asis
-- JOIN clases c ON asis.clase_id = c.id
-- JOIN alumnos a ON asis.alumno_id = a.id
-- ORDER BY c.nombre, asis.fecha DESC;

-- ============================================================
-- FIN DEL SCRIPT
-- ============================================================

