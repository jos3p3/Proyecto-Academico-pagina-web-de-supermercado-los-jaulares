/*
  Script de creación de base de datos para Los Jaulares (supermercado en línea)
  Este script crea el esquema, el usuario de la aplicación, las tablas y
  carga datos de ejemplo. Ejecutarlo completo con un usuario administrador
  de MySQL (por ejemplo root) desde MySQL Workbench.
*/
SET NAMES utf8mb4;

-- Sección de administración (ejecutar una vez en un entorno de desarrollo)
drop database if exists losjaulares;
drop user if exists 'usuario_jaulares'@'%';
drop user if exists 'usuario_jaulares'@'localhost';

-- Creación del esquema
CREATE DATABASE losjaulares
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- Usuario que utiliza la aplicación (ver application.properties)
-- Se crea también para 'localhost' para que funcione igual en MySQL 8 y en
-- MariaDB/XAMPP (donde un usuario anónimo local tendría prioridad sobre '%')
create user 'usuario_jaulares'@'%' identified by 'Jaulares_Clave.';
create user 'usuario_jaulares'@'localhost' identified by 'Jaulares_Clave.';

-- Se otorgan permisos específicos (CRUD) en lugar de todos los permisos
grant select, insert, update, delete on losjaulares.* to 'usuario_jaulares'@'%';
grant select, insert, update, delete on losjaulares.* to 'usuario_jaulares'@'localhost';
flush privileges;

use losjaulares;

-- --- Sección de Creación de Tablas ---

-- Tabla de categorías (Carnes y pescados, Frutas y verduras, ...)
create table categoria (
  id_categoria INT NOT NULL AUTO_INCREMENT,
  descripcion VARCHAR(50) NOT NULL,
  ruta_imagen VARCHAR(1024),
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_categoria),
  UNIQUE (descripcion))
  ENGINE = InnoDB;

-- Tabla de productos
create table producto (
  id_producto INT NOT NULL AUTO_INCREMENT,
  id_categoria INT NOT NULL,
  codigo VARCHAR(20) NOT NULL,
  descripcion VARCHAR(50) NOT NULL,
  subcategoria VARCHAR(30),
  detalle TEXT,
  caracteristicas TEXT,
  precio DECIMAL(12,2) NOT NULL CHECK (precio >= 0),
  existencias INT NOT NULL CHECK (existencias >= 0),
  ruta_imagen VARCHAR(1024),
  destacado BOOLEAN NOT NULL DEFAULT FALSE,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_producto),
  UNIQUE (codigo),
  INDEX ndx_producto_categoria (id_categoria),
  FOREIGN KEY fk_producto_categoria (id_categoria) REFERENCES categoria(id_categoria))
  ENGINE = InnoDB;

-- Tabla de ofertas (descuento por porcentaje o 2x1)
create table oferta (
  id_oferta INT NOT NULL AUTO_INCREMENT,
  id_producto INT NOT NULL,
  titulo VARCHAR(50) NOT NULL,
  descripcion VARCHAR(150),
  tipo ENUM('DESCUENTO', 'DOS_POR_UNO') NOT NULL,
  porcentaje INT NULL CHECK (porcentaje IS NULL OR (porcentaje BETWEEN 1 AND 99)),
  fecha_fin DATE NULL,
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_oferta),
  INDEX ndx_oferta_producto (id_producto),
  FOREIGN KEY fk_oferta_producto (id_producto) REFERENCES producto(id_producto))
  ENGINE = InnoDB;

-- Tabla de usuarios
create table usuario (
  id_usuario INT NOT NULL AUTO_INCREMENT,
  username VARCHAR(30) NOT NULL,
  password VARCHAR(512) NOT NULL,
  primer_nombre VARCHAR(30) NULL,
  segundo_nombre VARCHAR(30) NULL,
  correo VARCHAR(75) NOT NULL,
  telefono VARCHAR(25) NULL,
  ruta_imagen VARCHAR(1024),
  activo BOOLEAN NOT NULL DEFAULT TRUE,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario),
  UNIQUE (username),
  UNIQUE (correo))
  ENGINE = InnoDB;

-- Tabla de roles
create table rol (
  id_rol INT NOT NULL AUTO_INCREMENT,
  rol VARCHAR(25) NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_rol),
  UNIQUE (rol))
  ENGINE = InnoDB;

-- Tabla de relación entre usuarios y roles
create table usuario_rol (
  id_usuario INT NOT NULL,
  id_rol INT NOT NULL,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_usuario, id_rol),
  FOREIGN KEY fk_usuarioRol_usuario (id_usuario) REFERENCES usuario(id_usuario),
  FOREIGN KEY fk_usuarioRol_rol (id_rol) REFERENCES rol(id_rol))
  ENGINE = InnoDB;

-- Tabla de pedidos (pantalla "Mis pedidos")
create table pedido (
  id_pedido INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  tipo_entrega ENUM('DOMICILIO', 'TIENDA') NOT NULL,
  provincia VARCHAR(50),
  canton VARCHAR(50),
  distrito VARCHAR(50),
  direccion_facturacion VARCHAR(255),
  correo VARCHAR(75),
  metodo_pago ENUM('TARJETA', 'EFECTIVO') NOT NULL,
  titular_tarjeta VARCHAR(75),
  tarjeta_ultimos4 CHAR(4),
  subtotal DECIMAL(12,2) NOT NULL CHECK (subtotal >= 0),
  total DECIMAL(12,2) NOT NULL CHECK (total >= 0),
  estado ENUM('CONFIRMADO', 'PREPARANDO', 'ENVIANDO', 'ENTREGADO', 'CANCELADO') NOT NULL DEFAULT 'CONFIRMADO',
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_pedido),
  INDEX ndx_pedido_usuario (id_usuario),
  FOREIGN KEY fk_pedido_usuario (id_usuario) REFERENCES usuario(id_usuario))
  ENGINE = InnoDB;

-- Tabla de detalle de cada pedido (precio histórico)
create table detalle_pedido (
  id_detalle INT NOT NULL AUTO_INCREMENT,
  id_pedido INT NOT NULL,
  id_producto INT NOT NULL,
  cantidad INT NOT NULL CHECK (cantidad > 0),
  precio_unitario DECIMAL(12,2) NOT NULL CHECK (precio_unitario >= 0),
  subtotal DECIMAL(12,2) NOT NULL CHECK (subtotal >= 0),
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_detalle),
  INDEX ndx_detalle_pedido (id_pedido),
  INDEX ndx_detalle_producto (id_producto),
  UNIQUE (id_pedido, id_producto),
  FOREIGN KEY fk_detalle_pedido (id_pedido) REFERENCES pedido(id_pedido),
  FOREIGN KEY fk_detalle_producto (id_producto) REFERENCES producto(id_producto))
  ENGINE = InnoDB;

-- Tabla de mensajes del chat de soporte
create table mensaje (
  id_mensaje INT NOT NULL AUTO_INCREMENT,
  id_usuario INT NOT NULL,
  texto VARCHAR(500) NOT NULL,
  de_soporte BOOLEAN NOT NULL DEFAULT FALSE,
  fecha DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  fecha_creacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  fecha_modificacion TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id_mensaje),
  INDEX ndx_mensaje_usuario (id_usuario),
  FOREIGN KEY fk_mensaje_usuario (id_usuario) REFERENCES usuario(id_usuario))
  ENGINE = InnoDB;

-- --- Sección de Inserción de Datos ---

-- Inserción de categorías (íconos del prototipo)
INSERT INTO categoria (descripcion, ruta_imagen, activo) VALUES
('Carnes y pescados', '/img/categorias/carnes-pescados.png', true),
('Frutas y verduras', '/img/categorias/frutas-verduras.png', true),
('Abarrotes',         '/img/categorias/abarrotes.png',       true),
('Limpieza',          '/img/categorias/limpieza.png',        true),
('Farmacia',          '/img/categorias/farmacia.png',        true);

-- Inserción de productos (los primeros 6 son los "destacados" de la página de inicio)
INSERT INTO producto (id_categoria, codigo, descripcion, subcategoria, detalle, caracteristicas, precio, existencias, ruta_imagen, destacado, activo) VALUES
(3, '1001', 'Cereal Nesquik', 'Desayuno',
 'Cereal de trigo integral y maíz con sabor a chocolate, ideal para un desayuno completo. Fuente de fibra, vitaminas y minerales; disfrútelo con leche o yogurt.',
 'Presentación: 330 g\nGrano entero como primer ingrediente\nFortificado con vitaminas y minerales\nSabor a chocolate\nIdeal para el desayuno',
 6.00, 40, '/img/productos/cereal-nesquik.png', true, true),
(3, '1002', 'Yogurt', 'Lácteos',
 'Yogurt natural cremoso y bajo en grasa. Perfecto para acompañar frutas y cereales o para preparar batidos. Mantener en refrigeración.',
 'Presentación: 907 g\nBajo en grasa\nFuente de calcio\nMantener refrigerado entre 1 °C y 5 °C',
 5.00, 35, '/img/productos/yogurt.png', true, true),
(4, '1234', 'Shampoo', 'Cuidado personal',
 'Shampoo anticaspa de uso diario que limpia el cuero cabelludo y ayuda a controlar la caspa desde la primera lavada. Su fórmula de pH balanceado deja el cabello suave, fresco y con un aroma ligero.',
 'Piritiona de zinc (1%)\nAgua\nLauril sulfato de sodio\nLaureth sulfato de sodio\nDiestearato de glicol\nCloruro de sodio\nCarbonato de zinc\nFragancia\nCocamidopropil betaína\nXilenosulfonato de sodio\nDimeticona\nBenzoato de sodio\nCloruro de guar hidroxipropiltrimonio\nCarbonato de hidróxido de magnesio\nAzul 1\nRojo 33',
 8.00, 25, '/img/productos/shampoo.png', true, true),
(1, '1004', 'Alitas de pollo', 'Carnes',
 'Tiras de pollo empanizadas listas para hornear o freír. Crujientes por fuera y jugosas por dentro, ideales para compartir en familia.',
 'Presentación: 1 kg\nProducto congelado\nListo en 15 minutos al horno\nMantener a -18 °C',
 20.00, 15, '/img/productos/alitas-pollo.png', true, true),
(3, '1005', 'Leche Semidescremada', 'Lácteos',
 'Leche semidescremada de larga duración (UHT) con 2% de grasa. Aporta proteínas y calcio para toda la familia.',
 'Presentación: 1 L\n2% de grasa\nLarga duración (UHT)\nRefrigerar después de abierta',
 7.00, 50, '/img/productos/leche-semidescremada.png', true, true),
(3, '1006', 'Pan Blanco', 'Panadería',
 'Pan blanco de molde, suave y esponjoso, ideal para sándwiches y tostadas.',
 'Presentación: 680 g\nRebanadas uniformes\nConservar en un lugar fresco y seco',
 10.00, 30, '/img/productos/pan-blanco.png', true, true),
(3, '1007', 'Galletas con chispas de chocolate', 'Snacks',
 'Galletas horneadas con abundantes chispas de chocolate. Paquete familiar para compartir.',
 'Presentación: paquete familiar\nCon chispas de chocolate\nHorneadas',
 20.00, 40, '/img/productos/galletas.png', false, true),
(3, '1008', 'Aceite de oliva', 'Aceites',
 'Aceite para cocinar, freír y aderezar ensaladas. Por tiempo limitado llévese dos y pague solo uno.',
 'Presentación: 1 L\nIdeal para cocinar y freír\nLibre de colesterol',
 10.00, 20, '/img/productos/aceite-oliva.png', false, true),
(3, '1009', 'Mantequilla Numar', 'Lácteos',
 'Margarina para untar con un toque de miel, perfecta para el pan del desayuno y para repostería.',
 'Presentación: 500 g\nSabor a miel\nMantener refrigerada',
 20.00, 25, '/img/productos/mantequilla-numar.png', false, true),
(2, '1010', 'Ajo', 'Verduras',
 'Ajo fresco seleccionado, de sabor intenso. Indispensable para sofritos, salsas y adobos.',
 'Presentación: malla de 1 kg\nProducto fresco\nConservar en un lugar seco y ventilado',
 15.00, 60, '/img/productos/ajo.png', false, true),
(3, '1011', 'Arroz Tío Pelón', 'Granos',
 'Arroz 80% grano entero, graneado y de cocción rápida.',
 'Presentación: 1.8 kg\n80% grano entero\nRinde aproximadamente 18 porciones',
 20.00, 30, '/img/productos/arroz-tio-pelon.png', false, true),
(1, '1012', 'Filete de tilapia', 'Pescado',
 'Filetes de tilapia frescos y sin espinas, listos para cocinar a la plancha, al horno o empanizados.',
 'Presentación: 500 g\nSin espinas\nMantener refrigerado',
 12.50, 12, NULL, false, true),
(1, '1013', 'Camarón jumbo', 'Pescado',
 'Camarón jumbo pelado y desvenado, ideal para arroces, pastas y ceviches.',
 'Presentación: 454 g\nCongelado\nPelado y desvenado',
 18.00, 0, NULL, false, true),
(2, '1014', 'Banano', 'Frutas',
 'Banano maduro de producción nacional, ideal para meriendas y batidos. Precio por kilogramo.',
 'Precio por kg\nProducto nacional',
 1.50, 80, NULL, false, true),
(4, '1015', 'Detergente en polvo', 'Hogar',
 'Detergente en polvo para ropa blanca y de color, con aroma floral.',
 'Presentación: 1 kg\nAroma floral\nPara lavado a mano y en lavadora',
 6.75, 18, NULL, false, true),
(5, '1016', 'Acetaminofén 500 mg', 'Medicamentos',
 'Analgésico y antipirético para el alivio del dolor y la fiebre. Lea las indicaciones del empaque.',
 'Caja con 10 tabletas\n500 mg por tableta\nVenta libre',
 3.25, 40, NULL, false, true),
(5, '1017', 'Alcohol en gel', 'Cuidado personal',
 'Gel antibacterial con 70% de alcohol para la limpieza de manos sin agua.',
 'Presentación: 250 ml\n70% de alcohol\nCon aloe vera',
 4.50, 22, NULL, false, true);

-- Inserción de ofertas (las 5 primeras forman el carrusel de la página de inicio)
INSERT INTO oferta (id_producto, titulo, descripcion, tipo, porcentaje, fecha_fin, activo) VALUES
(7,  'Galletas',             'Galletas en rebaja en un 50% por 2 días',           'DESCUENTO',   50, NULL, true),
(8,  'Aceite de oliva',      'Aceite de oliva 2x1: lleve dos y pague solo uno',    'DOS_POR_UNO', NULL, NULL, true),
(9,  'Mantequilla Numar',    'Mantequilla Numar en oferta',                        'DESCUENTO',   35, NULL, true),
(10, 'Ajo',                  'Ajo fresco con 80% de descuento',                    'DESCUENTO',   80, NULL, true),
(11, 'Arroz Tío Pelón',      'Arroz Tío Pelón 1.8 kg a mitad de precio',           'DESCUENTO',   50, NULL, true),
(2,  'Yogurt',               'Yogurt natural 2x1 este fin de semana',              'DOS_POR_UNO', NULL, NULL, true),
(5,  'Leche semidescremada', 'Leche semidescremada con 20% de descuento',          'DESCUENTO',   20, NULL, true);

-- Inserción de usuarios (contraseñas encriptadas con BCrypt)
-- admin / admin123     andres / andres123     maria / maria123
INSERT INTO usuario (username, password, primer_nombre, segundo_nombre, correo, telefono, ruta_imagen, activo) VALUES
('admin',  '$2a$10$TMh77o9bAbqVvMovW.dwhOb5KjoAJbwctUxjRgfXGl7W7Z5GYOeaW', 'Administrador', NULL,    'admin@losjaulares.com', '2440-0000', NULL, true),
('andres', '$2a$10$Ukux1diDeAYEEzO3EoNdKO9y7Lt2dkkF47T0JbfxLVCjnxkbFi17K', 'Andres',        'Mora',  'andres@correo.com',     '8888-1234', NULL, true),
('maria',  '$2a$10$.SjoO5oJvb2FBXxy1rqkJuPEpy4WSOVdC4PsqTBOXtm48l8.0CkoG', 'María',         'Rojas', 'maria@correo.com',      '8777-5678', NULL, true);

-- Inserción de roles
INSERT INTO rol (rol) VALUES ('ADMIN'), ('USER');

-- Asignación de roles a usuarios
INSERT INTO usuario_rol (id_usuario, id_rol) VALUES
(1, 1), (1, 2), (2, 2), (3, 2);

-- Inserción de pedidos de ejemplo (fechas relativas para la pantalla "Mis pedidos")
INSERT INTO pedido (id_usuario, fecha, tipo_entrega, provincia, canton, distrito, direccion_facturacion, correo, metodo_pago, titular_tarjeta, tarjeta_ultimos4, subtotal, total, estado) VALUES
(2, NOW() - INTERVAL 1 HOUR,  'DOMICILIO', 'Alajuela', 'Alajuela', 'Río Segundo', NULL, 'andres@correo.com', 'EFECTIVO', NULL, NULL, 34.00, 34.00, 'CONFIRMADO'),
(2, NOW() - INTERVAL 3 HOUR,  'TIENDA',    NULL, NULL, NULL, 'Río Segundo, Alajuela, 20111', 'andres@correo.com', 'TARJETA', 'Andres Mora', '4242', 24.00, 21.20, 'PREPARANDO'),
(2, NOW() - INTERVAL 7 DAY,   'DOMICILIO', 'Alajuela', 'Alajuela', 'Río Segundo', NULL, 'andres@correo.com', 'EFECTIVO', NULL, NULL, 60.00, 30.00, 'ENTREGADO'),
(2, NOW() - INTERVAL 15 DAY,  'DOMICILIO', 'Alajuela', 'Alajuela', 'Río Segundo', NULL, 'andres@correo.com', 'EFECTIVO', NULL, NULL, 10.00, 5.00, 'CANCELADO'),
(3, NOW() - INTERVAL 2 HOUR,  'DOMICILIO', 'Heredia', 'Heredia', 'Mercedes', 'Mercedes, Heredia, 40101', 'maria@correo.com', 'TARJETA', 'María Rojas', '4444', 35.00, 13.00, 'ENVIANDO');

-- Inserción del detalle de los pedidos
INSERT INTO detalle_pedido (id_pedido, id_producto, cantidad, precio_unitario, subtotal) VALUES
(1, 1, 1, 6.00, 6.00),
(1, 3, 1, 8.00, 8.00),
(1, 4, 1, 20.00, 20.00),
(2, 5, 2, 5.60, 11.20),
(2, 6, 1, 10.00, 10.00),
(3, 7, 2, 10.00, 20.00),
(3, 11, 1, 10.00, 10.00),
(4, 2, 2, 5.00, 5.00),
(5, 8, 2, 10.00, 10.00),
(5, 10, 1, 3.00, 3.00);

-- Inserción de mensajes de ejemplo del chat de soporte
INSERT INTO mensaje (id_usuario, texto, de_soporte, fecha) VALUES
(2, '¿Cuál es el horario de entrega a domicilio?', false, NOW() - INTERVAL 1 DAY),
(2, 'Las entregas a domicilio se realizan de lunes a sábado de 8:00 a.m. a 7:00 p.m. El tiempo estimado es de 3 horas.', true, NOW() - INTERVAL 1 DAY);
