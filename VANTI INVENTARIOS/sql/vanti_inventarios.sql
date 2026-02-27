-- ============================================================
-- Script de base de datos: Sistema Inventario Activos Fijos
-- Empresa  : Vanti S.A.S
-- Autores  : Steven Galeano - Andres Nino
-- Programa : Analisis y Desarrollo de Software (ADSO)
-- Fecha    : 2024
-- ============================================================

CREATE DATABASE IF NOT EXISTS vanti_inventarios
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE vanti_inventarios;

-- Tabla de categorias de activos
CREATE TABLE IF NOT EXISTS categorias (
    id_categoria  INT          NOT NULL AUTO_INCREMENT,
    nombre        VARCHAR(100) NOT NULL,
    descripcion   TEXT,
    PRIMARY KEY (id_categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de ubicaciones fisicas dentro de la empresa
CREATE TABLE IF NOT EXISTS ubicaciones (
    id_ubicacion  INT          NOT NULL AUTO_INCREMENT,
    sede          VARCHAR(100) NOT NULL,
    area          VARCHAR(100) NOT NULL,
    ciudad        VARCHAR(80)  NOT NULL,
    PRIMARY KEY (id_ubicacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de responsables (custodios de activos)
CREATE TABLE IF NOT EXISTS responsables (
    id_responsable INT          NOT NULL AUTO_INCREMENT,
    nombre         VARCHAR(100) NOT NULL,
    apellido       VARCHAR(100) NOT NULL,
    cargo          VARCHAR(100),
    correo         VARCHAR(150),
    telefono       VARCHAR(20),
    PRIMARY KEY (id_responsable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla principal de activos fijos
CREATE TABLE IF NOT EXISTS activos_fijos (
    id_activo         INT            NOT NULL AUTO_INCREMENT,
    codigo_placa      VARCHAR(50)    NOT NULL UNIQUE,
    nombre            VARCHAR(150)   NOT NULL,
    descripcion       TEXT,
    marca             VARCHAR(80),
    modelo            VARCHAR(80),
    numero_serie      VARCHAR(100),
    id_categoria      INT            NOT NULL,
    id_ubicacion      INT            NOT NULL,
    id_responsable    INT            NOT NULL,
    fecha_adquisicion DATE           NOT NULL,
    valor_adquisicion DECIMAL(15,2)  NOT NULL DEFAULT 0.00,
    vida_util_anos    INT            DEFAULT 5,
    estado            ENUM('Activo','En Mantenimiento','Dado de Baja','En Traslado')
                      NOT NULL DEFAULT 'Activo',
    observaciones     TEXT,
    fecha_registro    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id_activo),
    CONSTRAINT fk_categoria   FOREIGN KEY (id_categoria)   REFERENCES categorias(id_categoria),
    CONSTRAINT fk_ubicacion   FOREIGN KEY (id_ubicacion)   REFERENCES ubicaciones(id_ubicacion),
    CONSTRAINT fk_responsable FOREIGN KEY (id_responsable) REFERENCES responsables(id_responsable)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Tabla de historial de movimientos de activos
CREATE TABLE IF NOT EXISTS movimientos (
    id_movimiento     INT  NOT NULL AUTO_INCREMENT,
    id_activo         INT  NOT NULL,
    id_ubicacion_orig INT  NOT NULL,
    id_ubicacion_dest INT  NOT NULL,
    fecha_movimiento  DATE NOT NULL,
    motivo            TEXT,
    PRIMARY KEY (id_movimiento),
    FOREIGN KEY (id_activo)         REFERENCES activos_fijos(id_activo),
    FOREIGN KEY (id_ubicacion_orig) REFERENCES ubicaciones(id_ubicacion),
    FOREIGN KEY (id_ubicacion_dest) REFERENCES ubicaciones(id_ubicacion)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Datos de prueba: categorias
INSERT INTO categorias (nombre, descripcion) VALUES
  ('Equipos de Computo',  'Computadores, portatiles, servidores y perifericos'),
  ('Mobiliario',          'Escritorios, sillas, archivadores y mesas de trabajo'),
  ('Vehiculos',           'Camionetas, motos y vehiculos de operacion en campo'),
  ('Equipos de Red',      'Switches, routers, access points y cableado estructurado'),
  ('Instrumentos',        'Equipos de medicion, herramientas tecnicas y de laboratorio');

-- Datos de prueba: ubicaciones
INSERT INTO ubicaciones (sede, area, ciudad) VALUES
  ('Sede Principal',  'Gerencia General',     'Bogota'),
  ('Sede Principal',  'Tecnologia',           'Bogota'),
  ('Sede Norte',      'Operaciones',          'Barranquilla'),
  ('Sede Occidente',  'Recursos Humanos',     'Cali'),
  ('Centro de Datos', 'Infraestructura TI',   'Bogota');

-- Datos de prueba: responsables
INSERT INTO responsables (nombre, apellido, cargo, correo, telefono) VALUES
  ('Carlos',   'Rodriguez', 'Jefe de TI',              'c.rodriguez@vanti.com.co', '3001234567'),
  ('Luisa',    'Martinez',  'Coordinadora de Activos',  'l.martinez@vanti.com.co',  '3109876543'),
  ('Andres',   'Garcia',    'Tecnico de Red',           'a.garcia@vanti.com.co',    '3205554321'),
  ('Marcela',  'Torres',    'Analista Financiero',      'm.torres@vanti.com.co',    '3157778899');

-- Datos de prueba: activos fijos
INSERT INTO activos_fijos
  (codigo_placa, nombre, descripcion, marca, modelo, numero_serie,
   id_categoria, id_ubicacion, id_responsable,
   fecha_adquisicion, valor_adquisicion, vida_util_anos, estado)
VALUES
  ('VTI-001', 'Computador HP EliteDesk',  'PC escritorio para gerencia',          'HP',     'EliteDesk 800',  'SN-HP-2023-001',  1, 1, 1, '2023-01-15',  3500000,  5, 'Activo'),
  ('VTI-002', 'Portatil Dell Latitude',   'Laptop para trabajo en campo',         'Dell',   'Latitude 5420',  'SN-DL-2022-145',  1, 3, 3, '2022-06-10',  4200000,  4, 'Activo'),
  ('VTI-003', 'Switch Cisco 24 puertos',  'Switch administrable de red LAN',      'Cisco',  'SG350-28',       'SN-CS-2021-007',  4, 5, 1, '2021-03-20',  8900000,  8, 'Activo'),
  ('VTI-004', 'Escritorio Ejecutivo',     'Escritorio en L para oficina',         'Offiho', 'EjL-200',        NULL,              2, 1, 2, '2020-11-05',  1200000, 10, 'Activo'),
  ('VTI-005', 'Camioneta Toyota Hilux',   'Vehiculo de operaciones zona norte',   'Toyota', 'Hilux 2022',     'VIN-TY-VNT-2022', 3, 3, 3, '2022-08-01', 95000000, 10, 'Activo');
