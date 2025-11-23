-- Esquema y datos de ejemplo para Roller Speed (MySQL/MariaDB)
-- Ejecutar después de tener creada la BD `rollerspeed`.
-- Charset recomendado: utf8mb4 / utf8mb4_unicode_ci

USE rollerspeed;

-- =========================
-- Tablas
-- =========================

CREATE TABLE IF NOT EXISTS alumnos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  fecha_nacimiento DATE NULL,
  genero ENUM('M','F','O') NULL,
  email VARCHAR(150) UNIQUE,
  telefono VARCHAR(30),
  fecha_registro TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS instructores (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombres VARCHAR(100) NOT NULL,
  apellidos VARCHAR(100) NOT NULL,
  email VARCHAR(150) UNIQUE,
  telefono VARCHAR(30),
  fecha_contratacion DATE NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS clases (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  nivel ENUM('Principiante','Intermedio','Avanzado') NOT NULL,
  horario VARCHAR(120) NOT NULL,
  cupo INT NOT NULL,
  instructor_id BIGINT,
  CONSTRAINT fk_clase_instructor FOREIGN KEY (instructor_id) REFERENCES instructores(id)
    ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS inscripciones (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  alumno_id BIGINT NOT NULL,
  clase_id BIGINT NOT NULL,
  fecha_inscripcion DATE NOT NULL,
  estado ENUM('ACTIVA','PENDIENTE','CANCELADA') NOT NULL DEFAULT 'ACTIVA',
  CONSTRAINT fk_ins_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_ins_clase FOREIGN KEY (clase_id) REFERENCES clases(id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS pagos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  alumno_id BIGINT NOT NULL,
  monto DECIMAL(12,2) NOT NULL,
  metodo ENUM('EFECTIVO','TRANSFERENCIA','TARJETA') NOT NULL,
  fecha_pago DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  estado ENUM('APLICADO','PENDIENTE','RECHAZADO') NOT NULL DEFAULT 'APLICADO',
  referencia VARCHAR(120),
  CONSTRAINT fk_pago_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS asistencia (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  clase_id BIGINT NOT NULL,
  alumno_id BIGINT NOT NULL,
  fecha DATE NOT NULL,
  presente BOOLEAN NOT NULL DEFAULT TRUE,
  CONSTRAINT fk_asist_clase FOREIGN KEY (clase_id) REFERENCES clases(id)
    ON UPDATE CASCADE ON DELETE CASCADE,
  CONSTRAINT fk_asist_alumno FOREIGN KEY (alumno_id) REFERENCES alumnos(id)
    ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS servicios (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nombre VARCHAR(120) NOT NULL,
  descripcion TEXT,
  precio DECIMAL(12,2) NOT NULL DEFAULT 0.00
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS eventos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  titulo VARCHAR(150) NOT NULL,
  fecha DATE NOT NULL,
  lugar VARCHAR(150),
  descripcion TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================
-- Datos de ejemplo
-- =========================

INSERT INTO instructores (nombres, apellidos, email, telefono, fecha_contratacion) VALUES
('Carlos', 'Pérez', 'carlos.perez@rollerspeed.com', '3001112233', '2023-01-10'),
('María', 'Gómez', 'maria.gomez@rollerspeed.com', '3002223344', '2023-03-15'),
('Luis', 'Rodríguez', 'luis.rod@rollerspeed.com', '3003334455', '2024-02-01')
ON DUPLICATE KEY UPDATE telefono = VALUES(telefono);

INSERT INTO alumnos (nombres, apellidos, fecha_nacimiento, genero, email, telefono) VALUES
('Ana', 'Martínez', '2010-05-12', 'F', 'ana.mtz@example.com', '3011111111'),
('Juan', 'López', '2009-09-23', 'M', 'juan.lopez@example.com', '3022222222'),
('Sofía', 'Hernández', '2012-03-08', 'F', 'sofia.hdz@example.com', '3033333333'),
('Diego', 'Torres', '2011-12-19', 'M', 'diego.torres@example.com', '3044444444'),
('Valentina', 'Rivas', '2010-07-01', 'F', 'vale.rivas@example.com', '3055555555')
ON DUPLICATE KEY UPDATE telefono = VALUES(telefono);

-- Clases (asignando instructores)
INSERT INTO clases (nombre, nivel, horario, cupo, instructor_id) VALUES
('Iniciación al patinaje', 'Principiante', 'Lun-Mie-Vie 4:00-5:00 PM', 20, 1),
('Técnica intermedia', 'Intermedio', 'Mar-Jue 5:00-6:30 PM', 15, 2),
('Alto rendimiento', 'Avanzado', 'Sab 8:00-10:00 AM', 12, 3);

-- Inscripciones
INSERT INTO inscripciones (alumno_id, clase_id, fecha_inscripcion, estado) VALUES
(1, 1, CURDATE(), 'ACTIVA'),
(2, 1, CURDATE(), 'ACTIVA'),
(3, 2, CURDATE(), 'ACTIVA'),
(4, 3, CURDATE(), 'PENDIENTE'),
(5, 2, CURDATE(), 'ACTIVA');

-- Pagos
INSERT INTO pagos (alumno_id, monto, metodo, fecha_pago, estado, referencia) VALUES
(1, 120000, 'EFECTIVO', NOW(), 'APLICADO', 'EF-001'),
(2, 120000, 'TRANSFERENCIA', NOW(), 'APLICADO', 'TR-002'),
(3, 150000, 'TARJETA', NOW(), 'APLICADO', 'TJ-003'),
(4, 180000, 'EFECTIVO', NOW(), 'PENDIENTE', 'EF-004');

-- Asistencia (última semana)
INSERT INTO asistencia (clase_id, alumno_id, fecha, presente) VALUES
(1, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), TRUE),
(1, 2, DATE_SUB(CURDATE(), INTERVAL 1 DAY), TRUE),
(2, 3, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE),
(3, 4, DATE_SUB(CURDATE(), INTERVAL 3 DAY), FALSE),
(2, 5, DATE_SUB(CURDATE(), INTERVAL 2 DAY), TRUE);

-- Servicios
INSERT INTO servicios (nombre, descripcion, precio) VALUES
('Clases para principiantes', 'Aprendizaje básico de equilibrio, frenado y giro.', 120000),
('Entrenamiento intermedio', 'Perfeccionamiento de técnica, velocidad y resistencia.', 150000),
('Preparación para competencias', 'Plan de alto rendimiento y estrategia de carrera.', 180000)
ON DUPLICATE KEY UPDATE precio = VALUES(precio);

-- Eventos
INSERT INTO eventos (titulo, fecha, lugar, descripcion) VALUES
('Festival Roller Kids', DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'Parque Central', 'Jornada recreativa y exhibición de nuevos talentos.'),
('Copa Santa Marta', DATE_ADD(CURDATE(), INTERVAL 45 DAY), 'Pista Municipal', 'Competencia local de patinaje de velocidad.'),
('Clínica Técnica con Invitado', DATE_ADD(CURDATE(), INTERVAL 60 DAY), 'Sede Roller Speed', 'Sesión especial de técnica avanzada y tips de competición.');
