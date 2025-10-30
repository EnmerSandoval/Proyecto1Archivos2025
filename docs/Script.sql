-- ============================================
-- FITMANAGER — Esquema, funciones, tablas, datos
-- Ejecutar conectado a la BD: fitmanager
-- ============================================

SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SET check_function_bodies = off;
SET client_min_messages = warning;

BEGIN;

-- 1) Esquema propio
CREATE SCHEMA IF NOT EXISTS fitmanager;
-- Prioriza el esquema fitmanager en la búsqueda de objetos
SET search_path = fitmanager, public, pg_catalog;

-- 2) Funciones usadas en DEFAULTs
CREATE OR REPLACE FUNCTION get_estado_id(p_nombre text)
RETURNS smallint
LANGUAGE plpgsql
AS $$
DECLARE v_id smallint;
BEGIN
  SELECT id_estado INTO v_id FROM fitmanager.cat_estado WHERE nombre = p_nombre LIMIT 1;
  IF v_id IS NULL THEN
    RAISE EXCEPTION 'Estado % no existe en cat_estado', p_nombre;
  END IF;
  RETURN v_id;
END;
$$;

CREATE OR REPLACE FUNCTION get_estado_solicitud_id(p_nombre text)
RETURNS smallint
LANGUAGE plpgsql
AS $$
DECLARE v_id smallint;
BEGIN
  SELECT id_estado INTO v_id FROM fitmanager.cat_estado_solicitud WHERE nombre = p_nombre LIMIT 1;
  IF v_id IS NULL THEN
    RAISE EXCEPTION 'Estado % no existe en cat_estado_solicitud', p_nombre;
  END IF;
  RETURN v_id;
END;
$$;

-- 3) Tablas
CREATE TABLE IF NOT EXISTS agencia
(
  id_agencia bigserial PRIMARY KEY,
  nombre varchar(120) NOT NULL,
  direccion varchar(250),
  tipo varchar(60),
  CONSTRAINT agencia_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS cat_estado
(
  id_estado smallserial PRIMARY KEY,
  nombre varchar(30) NOT NULL,
  activo boolean NOT NULL DEFAULT true,
  CONSTRAINT cat_estado_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS cat_estado_solicitud
(
  id_estado smallserial PRIMARY KEY,
  nombre varchar(30) NOT NULL,
  activo boolean NOT NULL DEFAULT true,
  CONSTRAINT cat_estado_solicitud_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS cat_metodo_pago
(
  id_metodo smallserial PRIMARY KEY,
  nombre varchar(40) NOT NULL,
  activo boolean NOT NULL DEFAULT true,
  CONSTRAINT cat_metodo_pago_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS plan_membresia
(
  id_plan bigserial PRIMARY KEY,
  nombre varchar(80) NOT NULL,
  precio numeric(12,2) NOT NULL DEFAULT 0,
  descuento numeric(5,2) NOT NULL DEFAULT 0,
  CONSTRAINT plan_membresia_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS tipo_rol
(
  id_rol smallserial PRIMARY KEY,
  nombre varchar(40) NOT NULL,
  CONSTRAINT tipo_rol_nombre_key UNIQUE (nombre)
);

CREATE TABLE IF NOT EXISTS usuario
(
  id_usuario bigserial PRIMARY KEY,
  cui varchar(20),
  nombre varchar(80) NOT NULL,
  apellidos varchar(120) NOT NULL,
  telefono varchar(30),
  username varchar(120),
  password_hash text NOT NULL,
  id_agencia bigint,
  id_estado smallint NOT NULL DEFAULT get_estado_id('ACTIVO'),
  created_at timestamptz NOT NULL DEFAULT now(),
  salt varchar(64),
  id_rol smallint NOT NULL,
  CONSTRAINT usuario_username_key UNIQUE (username)
);

CREATE TABLE IF NOT EXISTS cliente
(
  id_cliente bigserial PRIMARY KEY,
  cui varchar(20),
  nombre varchar(120) NOT NULL,
  telefono varchar(30),
  email varchar(120),
  fecha_registro date NOT NULL DEFAULT CURRENT_DATE,
  id_estado smallint NOT NULL DEFAULT get_estado_id('ACTIVO'),
  id_plan bigint,
  fecha_fin_plan date
);

CREATE TABLE IF NOT EXISTS entrenador_cliente
(
  id_asignacion bigserial PRIMARY KEY,
  id_trainer bigint NOT NULL,
  id_cliente bigint NOT NULL,
  fecha_asignacion date NOT NULL DEFAULT CURRENT_DATE,
  motivo varchar(200)
);

CREATE TABLE IF NOT EXISTS maquina
(
  id_maquina bigserial PRIMARY KEY,
  nombre varchar(120) NOT NULL,
  categoria varchar(80),
  id_estado smallint NOT NULL DEFAULT get_estado_id('ACTIVO')
);

CREATE TABLE IF NOT EXISTS maquinas_agencia
(
  id_agencia bigint NOT NULL,
  id_maquina bigint NOT NULL,
  cantidad integer NOT NULL DEFAULT 1,
  id_estado smallint NOT NULL DEFAULT get_estado_id('ACTIVO'),
  CONSTRAINT maquinas_agencia_pkey PRIMARY KEY (id_agencia, id_maquina)
);

CREATE TABLE IF NOT EXISTS rutina
(
  id_rutina bigserial PRIMARY KEY,
  id_cliente bigint NOT NULL,
  id_trainer bigint NOT NULL,
  cuerpo_muscular varchar(80),
  nombre_objetivo varchar(160),
  numero_series integer,
  explicaciones text,
  duracion_min integer,
  id_estado smallint NOT NULL DEFAULT get_estado_id('ACTIVO'),
  fecha_inicio date DEFAULT CURRENT_DATE,
  created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS solicitud_cambio_entrenador
(
  id_solicitud bigserial PRIMARY KEY,
  id_cliente bigint NOT NULL,
  id_trainer_nuevo bigint NOT NULL,
  id_trainer_actual bigint,
  observaciones varchar(250),
  id_estado smallint NOT NULL DEFAULT get_estado_solicitud_id('PENDIENTE'),
  fecha_solicitud timestamptz NOT NULL DEFAULT now(),
  fecha_resolucion timestamptz
);

CREATE TABLE IF NOT EXISTS asistencia
(
  id_asistencia bigserial PRIMARY KEY,
  id_cliente bigint NOT NULL,
  id_agencia bigint NOT NULL,
  id_trainer bigint,
  fecha_hora timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE IF NOT EXISTS pago_membresia
(
  id_pago bigserial PRIMARY KEY,
  id_cliente bigint NOT NULL,
  id_plan bigint NOT NULL,
  fecha_pago timestamptz NOT NULL DEFAULT now(),
  meses integer NOT NULL DEFAULT 1,
  periodo_inicio date,
  periodo_fin date,
  monto numeric(12,2),
  id_metodo smallint NOT NULL,
  id_agencia bigint,
  id_usuario bigint,
  referencia text
);

-- 4) FKs e índices
ALTER TABLE asistencia
  ADD CONSTRAINT asistencia_id_agencia_fkey FOREIGN KEY (id_agencia) REFERENCES fitmanager.agencia (id_agencia) ON DELETE RESTRICT,
  ADD CONSTRAINT asistencia_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES fitmanager.cliente (id_cliente) ON DELETE CASCADE,
  ADD CONSTRAINT asistencia_id_trainer_fkey FOREIGN KEY (id_trainer) REFERENCES fitmanager.usuario (id_usuario) ON DELETE SET NULL;

ALTER TABLE cliente
  ADD CONSTRAINT cliente_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado (id_estado),
  ADD CONSTRAINT cliente_id_plan_fkey FOREIGN KEY (id_plan) REFERENCES fitmanager.plan_membresia (id_plan) ON DELETE SET NULL;

ALTER TABLE entrenador_cliente
  ADD CONSTRAINT entrenador_cliente_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES fitmanager.cliente (id_cliente) ON DELETE CASCADE,
  ADD CONSTRAINT entrenador_cliente_id_trainer_fkey FOREIGN KEY (id_trainer) REFERENCES fitmanager.usuario (id_usuario) ON DELETE RESTRICT;

ALTER TABLE maquina
  ADD CONSTRAINT maquina_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado (id_estado);

ALTER TABLE maquinas_agencia
  ADD CONSTRAINT maquinas_agencia_id_agencia_fkey FOREIGN KEY (id_agencia) REFERENCES fitmanager.agencia (id_agencia) ON DELETE CASCADE,
  ADD CONSTRAINT maquinas_agencia_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado (id_estado),
  ADD CONSTRAINT maquinas_agencia_id_maquina_fkey FOREIGN KEY (id_maquina) REFERENCES fitmanager.maquina (id_maquina) ON DELETE RESTRICT;

ALTER TABLE pago_membresia
  ADD CONSTRAINT pago_membresia_id_agencia_fkey FOREIGN KEY (id_agencia) REFERENCES fitmanager.agencia (id_agencia),
  ADD CONSTRAINT pago_membresia_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES fitmanager.cliente (id_cliente) ON DELETE CASCADE,
  ADD CONSTRAINT pago_membresia_id_metodo_fkey FOREIGN KEY (id_metodo) REFERENCES fitmanager.cat_metodo_pago (id_metodo),
  ADD CONSTRAINT pago_membresia_id_plan_fkey FOREIGN KEY (id_plan) REFERENCES fitmanager.plan_membresia (id_plan),
  ADD CONSTRAINT pago_membresia_id_usuario_fkey FOREIGN KEY (id_usuario) REFERENCES fitmanager.usuario (id_usuario);

ALTER TABLE rutina
  ADD CONSTRAINT rutina_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES fitmanager.cliente (id_cliente) ON DELETE CASCADE,
  ADD CONSTRAINT rutina_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado (id_estado),
  ADD CONSTRAINT rutina_id_trainer_fkey FOREIGN KEY (id_trainer) REFERENCES fitmanager.usuario (id_usuario) ON DELETE RESTRICT;

ALTER TABLE solicitud_cambio_entrenador
  ADD CONSTRAINT solicitud_cambio_entrenador_id_cliente_fkey FOREIGN KEY (id_cliente) REFERENCES fitmanager.cliente (id_cliente) ON DELETE CASCADE,
  ADD CONSTRAINT solicitud_cambio_entrenador_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado_solicitud (id_estado),
  ADD CONSTRAINT solicitud_cambio_entrenador_id_trainer_actual_fkey FOREIGN KEY (id_trainer_actual) REFERENCES fitmanager.usuario (id_usuario) ON DELETE SET NULL,
  ADD CONSTRAINT solicitud_cambio_entrenador_id_trainer_nuevo_fkey FOREIGN KEY (id_trainer_nuevo) REFERENCES fitmanager.usuario (id_usuario) ON DELETE RESTRICT;

ALTER TABLE usuario
  ADD CONSTRAINT usuario_id_agencia_fkey FOREIGN KEY (id_agencia) REFERENCES fitmanager.agencia (id_agencia) ON UPDATE CASCADE,
  ADD CONSTRAINT usuario_id_estado_fkey FOREIGN KEY (id_estado) REFERENCES fitmanager.cat_estado (id_estado),
  ADD CONSTRAINT usuario_id_rol_fkey FOREIGN KEY (id_rol) REFERENCES fitmanager.tipo_rol (id_rol) ON UPDATE CASCADE;

CREATE INDEX IF NOT EXISTS idx_usuario_agencia ON fitmanager.usuario(id_agencia);
CREATE INDEX IF NOT EXISTS idx_usuario_rol     ON fitmanager.usuario(id_rol);

-- 5) Datos (en formato INSERT para pgAdmin)

-- Catálogos
INSERT INTO fitmanager.cat_estado (id_estado, nombre, activo) VALUES
(1,'ACTIVO',true),
(2,'INACTIVO',true)
ON CONFLICT (id_estado) DO NOTHING;

INSERT INTO fitmanager.cat_estado_solicitud (id_estado, nombre, activo) VALUES
(1,'PENDIENTE',true),
(2,'APROBADA',true),
(3,'RECHAZADA',true)
ON CONFLICT (id_estado) DO NOTHING;

INSERT INTO fitmanager.cat_metodo_pago (id_metodo, nombre, activo) VALUES
(1,'EFECTIVO',true),
(2,'TRANSFERENCIA',true),
(3,'TARJETA',true)
ON CONFLICT (id_metodo) DO NOTHING;

INSERT INTO fitmanager.plan_membresia (id_plan, nombre, precio, descuento) VALUES
(1,'BASICA',100.00,0.00),
(2,'INTERMEDIA',180.00,5.00),
(3,'PREMIUM',250.00,10.00)
ON CONFLICT (id_plan) DO NOTHING;

-- Agencia
INSERT INTO fitmanager.agencia (id_agencia, nombre, direccion, tipo) VALUES
(1,'Sucursal Central','Zona 3 Quetzaltenango','SEDE'),
(3,'Sucursal Norte','Zona 2 Quetzaltenango','SEDE'),
(4,'Sucursal Sur','Zona 7 Quetzaltenango','SEDE'),
(5,'Bodega Central','Zona 1 Quetzaltenango','BODEGA')
ON CONFLICT (id_agencia) DO NOTHING;

-- Roles
INSERT INTO fitmanager.tipo_rol (id_rol, nombre) VALUES
(1,'ADMIN'),
(3,'RECEPCIONISTA'),
(4,'ENTRENADOR')
ON CONFLICT (id_rol) DO NOTHING;

-- Usuarios (requiere agencia, estado y rol)
INSERT INTO fitmanager.usuario
(id_usuario, cui, nombre, apellidos, telefono, username, password_hash, id_agencia, id_estado, created_at, salt, id_rol)
VALUES
(3,'2203846681201','JULIO','FONSECA','86738404','julio','57834f4ce8c99aaab24787c2ef9051d3bd0adbd79013b154410710a0b3f4b527',1,1,'2025-09-25 01:51:54.318061-06','16',4),
(4,'1122334455','JUAN','CASIA','12345678','juancasia','a8a1be0a1b83c956fca3b0593e6bf49735c2fd63ea773730077769afa1268787',1,1,'2025-09-25 05:04:49.843495-06','fd87069ff4f537cdc7c7ac924e275e3a',4),
(5,'94785345','LUIS ALBERTO','SANTIZO','38479384','luisito','1a01ff054ca88b95a68af819d250d62a146d8a86643573cd3136b734f086a775',5,1,'2025-09-25 07:25:31.737974-06','56387d67ca1f0406def7090c1ec935d3',4),
(2,'3301795511201','Enmer','Sandoval','56346098','admin','57834f4ce8c99aaab24787c2ef9051d3bd0adbd79013b154410710a0b3f4b527',1,1,'2025-09-24 11:24:13.548732-06','16',3)
ON CONFLICT (id_usuario) DO NOTHING;

-- Clientes
INSERT INTO fitmanager.cliente
(id_cliente, cui, nombre, telefono, email, fecha_registro, id_estado, id_plan, fecha_fin_plan)
VALUES
(1,'1234567890101','Cliente Demo','5555-0000','demo@fit.com','2025-09-25',1,NULL,'2025-11-24'),
(3,'8374384','victor','9348347','vict@gmail.com','2025-09-25',1,2,'2025-10-24'),
(2,'938423904','LUIS DAVID CONTRERAS','83477374','lusitio@gmail.com','2025-09-25',1,2,'2026-05-24')
ON CONFLICT (id_cliente) DO NOTHING;

-- Entrenador_Cliente
INSERT INTO fitmanager.entrenador_cliente
(id_asignacion, id_trainer, id_cliente, fecha_asignacion, motivo)
VALUES
(1,4,2,'2025-09-25',NULL),
(2,3,3,'2025-09-25',NULL)
ON CONFLICT (id_asignacion) DO NOTHING;

-- Asistencia
INSERT INTO fitmanager.asistencia
(id_asistencia, id_cliente, id_agencia, id_trainer, fecha_hora)
VALUES
(1,3,1,4,'2025-09-25 10:00:21.965907-06')
ON CONFLICT (id_asistencia) DO NOTHING;

-- Pagos
INSERT INTO fitmanager.pago_membresia
(id_pago, id_cliente, id_plan, fecha_pago, meses, periodo_inicio, periodo_fin, monto, id_metodo, id_agencia, id_usuario, referencia)
VALUES
(1,1,1,'2025-09-25 03:29:01.01506-06',2,'2025-09-25','2025-11-24',200.00,1,1,2,'Pago demo'),
(2,3,2,'2025-09-25 07:53:43.286633-06',1,'2025-09-25','2025-10-24',171.00,1,1,2,NULL),
(3,2,2,'2025-09-25 09:10:06.685162-06',4,'2025-09-25','2026-01-24',684.00,3,1,2,'Pago en mostrador')
ON CONFLICT (id_pago) DO NOTHING;

-- (maquina, maquinas_agencia, rutina, solicitud_cambio_entrenador) no traen filas en el backup.

-- 6) Ajuste de secuencias (igual al backup)
SELECT setval('fitmanager.agencia_id_agencia_seq', 5, true);
SELECT setval('fitmanager.asistencia_id_asistencia_seq', 1, true);
SELECT setval('fitmanager.cat_estado_id_estado_seq', 4, true);
SELECT setval('fitmanager.cat_estado_solicitud_id_estado_seq', 6, true);
SELECT setval('fitmanager.cat_metodo_pago_id_metodo_seq', 3, true);
SELECT setval('fitmanager.cliente_id_cliente_seq', 3, true);
SELECT setval('fitmanager.entrenador_cliente_id_asignacion_seq', 2, true);
SELECT setval('fitmanager.maquina_id_maquina_seq', 1, false);
SELECT setval('fitmanager.pago_membresia_id_pago_seq', 3, true);
SELECT setval('fitmanager.plan_membresia_id_plan_seq', 3, true);
SELECT setval('fitmanager.rutina_id_rutina_seq', 1, false);
SELECT setval('fitmanager.solicitud_cambio_entrenador_id_solicitud_seq', 1, false);
SELECT setval('fitmanager.tipo_rol_id_rol_seq', 4, true);
SELECT setval('fitmanager.usuario_id_usuario_seq', 5, true);

COMMIT;

-- (Opcional) Si quieres que este esquema sea el predeterminado al reconectar:
-- ALTER DATABASE fitmanager SET search_path = fitmanager, public, pg_catalog;
