-- Script de inicialización MySQL para Roller Speed (Fase 1)
-- Crea base de datos, usuario y privilegios mínimos.
-- Ajusta contraseñas de ser necesario antes de ejecutar.

-- 1) Crear base de datos
CREATE DATABASE IF NOT EXISTS rollerspeed
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

-- 2) Crear usuario de aplicación (solo ejemplo; cambia la contraseña en producción)
CREATE USER IF NOT EXISTS 'rs_user'@'%' IDENTIFIED BY 'rs_pass';

-- 3) Otorgar privilegios sobre la base de datos al usuario
GRANT ALL PRIVILEGES ON rollerspeed.* TO 'rs_user'@'%';
FLUSH PRIVILEGES;

-- 4) (Opcional) Verificar
-- SHOW GRANTS FOR 'rs_user'@'%';
-- USE rollerspeed;
-- SELECT 1;
