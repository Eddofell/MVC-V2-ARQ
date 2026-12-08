-- =====================================================================
-- Bases de datos de la versión 2 (principios, seguridad y CQRS)
-- Requiere MySQL 8.0.16 o superior (para que se apliquen los CHECK).
--
-- CQRS: se crean DOS bases.
--   * tienda_v2          -> ESCRITURA (comandos). Fuente de verdad.
--   * tienda_v2_lectura  -> LECTURA (consultas). Copia que la aplicación
--                           mantiene sincronizada.
--
-- No toca la base `tienda` que usa la versión original del proyecto.
-- Ejecutar con un usuario administrador de MySQL (por ejemplo root).
-- =====================================================================


-- =====================================================================
-- 1. BASE DE ESCRITURA (comandos)
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `tienda_v2` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `tienda_v2`;

-- Productos: código único, valores no negativos y campos de auditoría
CREATE TABLE IF NOT EXISTS `producto` (
  `id`             INT           NOT NULL AUTO_INCREMENT,
  `codigo`         VARCHAR(20)   NOT NULL,
  `nombre`         VARCHAR(50)   NOT NULL,
  `precio`         DECIMAL(10,2) NOT NULL,
  `cantidad`       INT           NOT NULL,
  `creado_por`     VARCHAR(30)   NULL,
  `creado_en`      DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `modificado_por` VARCHAR(30)   NULL,
  `modificado_en`  DATETIME      NULL ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `uq_producto_codigo`    UNIQUE (`codigo`),
  CONSTRAINT `chk_producto_precio`   CHECK (`precio` >= 0),
  CONSTRAINT `chk_producto_cantidad` CHECK (`cantidad` >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Usuarios de la aplicación (autenticación) con su rol (autorización).
-- La contraseña se guarda como hash PBKDF2-HMAC-SHA256 con sal, nunca
-- en texto plano.
CREATE TABLE IF NOT EXISTS `usuario` (
  `id`              INT          NOT NULL AUTO_INCREMENT,
  `nombre_usuario`  VARCHAR(30)  NOT NULL,
  `hash_contrasena` VARCHAR(255) NOT NULL,
  `rol`             ENUM('ADMIN','EDITOR','LECTOR') NOT NULL,
  `activo`          BOOLEAN      NOT NULL DEFAULT TRUE,
  `creado_en`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  CONSTRAINT `uq_usuario_nombre` UNIQUE (`nombre_usuario`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Bitácora de auditoría: inicios de sesión y operaciones sobre productos
CREATE TABLE IF NOT EXISTS `bitacora` (
  `id`      BIGINT       NOT NULL AUTO_INCREMENT,
  `fecha`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `usuario` VARCHAR(30)  NOT NULL,
  `accion`  VARCHAR(30)  NOT NULL,
  `detalle` VARCHAR(255) NULL,
  PRIMARY KEY (`id`),
  KEY `idx_bitacora_fecha` (`fecha`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Usuarios de PRUEBA (solo para desarrollo). Contraseñas en README.md.
-- Cámbielas o elimínelas antes de usar el sistema con datos reales.
INSERT IGNORE INTO `usuario` (`nombre_usuario`, `hash_contrasena`, `rol`) VALUES
  ('admin',  'pbkdf2_sha256$210000$ho1IqyX4v2qag25nlii6FQ==$A4MJ3BxEdcJdcMWlezqccUjMdgdHL9+NF6aE28F59oY=', 'ADMIN'),
  ('editor', 'pbkdf2_sha256$210000$mq5ZX6fDXv8e45aHt+tiBQ==$5jNr0oQ7yNSM5qo6cjYQkNmY1bqRV/UKa0GWEGrlK5o=', 'EDITOR'),
  ('lector', 'pbkdf2_sha256$210000$KHk5t0YcH6gqVrX9mbrtJA==$dBQFE1+d9hUrC13H+ReztLf0v7Q/NwDEn5N32VhjsEc=', 'LECTOR');

-- (Opcional) Copiar los productos de la base original
-- INSERT IGNORE INTO tienda_v2.producto (codigo, nombre, precio, cantidad, creado_por)
--   SELECT codigo, nombre, precio, cantidad, 'migracion' FROM tienda.producto;


-- =====================================================================
-- 2. BASE DE LECTURA (consultas)
-- Modelo de lectura: solo los datos que se muestran, sin campos de
-- auditoría. El `id` es el mismo que en la base de escritura. La
-- aplicación la reconstruye al arrancar, así que no hace falta llenarla.
-- =====================================================================
CREATE DATABASE IF NOT EXISTS `tienda_v2_lectura` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `tienda_v2_lectura`;

CREATE TABLE IF NOT EXISTS `producto_lectura` (
  `id`            INT           NOT NULL,
  `codigo`        VARCHAR(20)   NOT NULL,
  `nombre`        VARCHAR(50)   NOT NULL,
  `precio`        DECIMAL(10,2) NOT NULL,
  `cantidad`      INT           NOT NULL,
  `actualizado_en` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_producto_lectura_codigo` (`codigo`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


-- =====================================================================
-- 3. USUARIOS DE MySQL con MÍNIMO PRIVILEGIO (ya no se usa root).
-- Ambos exigen conexión cifrada (SSL/TLS).
-- Cambie las contraseñas aquí y en config/db.properties.
-- =====================================================================

-- Escritura: modifica productos, lee usuarios, escribe la bitácora y
-- actualiza la base de lectura (proyección).
CREATE USER IF NOT EXISTS 'tienda_escritura'@'localhost'
  IDENTIFIED BY 'cambia_contrasena_escritura'
  REQUIRE SSL;
GRANT SELECT, INSERT, UPDATE, DELETE ON `tienda_v2`.`producto`                 TO 'tienda_escritura'@'localhost';
GRANT SELECT                         ON `tienda_v2`.`usuario`                  TO 'tienda_escritura'@'localhost';
GRANT INSERT                         ON `tienda_v2`.`bitacora`                 TO 'tienda_escritura'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE ON `tienda_v2_lectura`.`producto_lectura` TO 'tienda_escritura'@'localhost';

-- Lectura: SOLO puede consultar la base de lectura.
CREATE USER IF NOT EXISTS 'tienda_lectura'@'localhost'
  IDENTIFIED BY 'cambia_contrasena_lectura'
  REQUIRE SSL;
GRANT SELECT ON `tienda_v2_lectura`.`producto_lectura` TO 'tienda_lectura'@'localhost';

FLUSH PRIVILEGES;
