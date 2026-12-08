-- =====================================================================
-- Productos de ejemplo (códigos 1 al 40) para la versión 2.
-- Se pueden ejecutar con root o con el usuario `tienda_escritura`.
--
-- INSERT IGNORE: si un código ya existe, se conserva el producto actual
-- y no se sobrescribe.
-- =====================================================================

INSERT IGNORE INTO tienda_v2.producto (codigo, nombre, precio, cantidad, creado_por) VALUES
  ('1',  'Manzana roja (kg)',          42.50, 120, 'semilla'),
  ('2',  'Plátano (kg)',               24.90, 150, 'semilla'),
  ('3',  'Naranja (kg)',               22.00, 200, 'semilla'),
  ('4',  'Fresa (caja 500 g)',         55.00,  40, 'semilla'),
  ('5',  'Uva verde (kg)',             79.90,  35, 'semilla'),
  ('6',  'Mango Ataulfo (kg)',         38.00,  90, 'semilla'),
  ('7',  'Piña (pieza)',               35.00,  25, 'semilla'),
  ('8',  'Sandía (kg)',                14.50,  60, 'semilla'),
  ('9',  'Papaya maradol (kg)',        29.90,  30, 'semilla'),
  ('10', 'Limón (kg)',                 32.00, 110, 'semilla'),
  ('11', 'Aguacate Hass (kg)',         89.00,  45, 'semilla'),
  ('12', 'Pera (kg)',                  48.00,  50, 'semilla'),
  ('13', 'Kiwi (pieza)',                9.50,  80, 'semilla'),
  ('14', 'Melón chino (pieza)',        42.00,  20, 'semilla'),
  ('15', 'Durazno (kg)',               52.00,  40, 'semilla'),
  ('16', 'Jitomate saladet (kg)',      28.50, 130, 'semilla'),
  ('17', 'Cebolla blanca (kg)',        26.00, 100, 'semilla'),
  ('18', 'Papa (kg)',                  27.90, 140, 'semilla'),
  ('19', 'Zanahoria (kg)',             18.00,  90, 'semilla'),
  ('20', 'Lechuga romana (pieza)',     19.50,  35, 'semilla'),
  ('21', 'Brócoli (kg)',               45.00,  30, 'semilla'),
  ('22', 'Pepino (kg)',                21.00,  60, 'semilla'),
  ('23', 'Chile jalapeño (kg)',        36.00,  50, 'semilla'),
  ('24', 'Calabacita (kg)',            29.00,  45, 'semilla'),
  ('25', 'Elote (pieza)',               8.50, 100, 'semilla'),
  ('26', 'Arroz blanco (1 kg)',        32.90,  80, 'semilla'),
  ('27', 'Frijol negro (1 kg)',        39.50,  70, 'semilla'),
  ('28', 'Pasta spaghetti (500 g)',    18.90,  90, 'semilla'),
  ('29', 'Tortilla de maíz (1 kg)',    24.00, 150, 'semilla'),
  ('30', 'Pan de caja (680 g)',        49.00,  40, 'semilla'),
  ('31', 'Leche entera (1 L)',         28.50, 120, 'semilla'),
  ('32', 'Huevo blanco (12 pzas)',     45.00,  60, 'semilla'),
  ('33', 'Queso panela (400 g)',       68.00,  25, 'semilla'),
  ('34', 'Yogur natural (1 kg)',       42.00,  30, 'semilla'),
  ('35', 'Pechuga de pollo (kg)',     129.00,  35, 'semilla'),
  ('36', 'Carne molida de res (kg)',  165.00,  25, 'semilla'),
  ('37', 'Filete de tilapia (kg)',    139.00,  20, 'semilla'),
  ('38', 'Atún en agua (lata 140 g)',  21.50, 100, 'semilla'),
  ('39', 'Avena en hojuelas (1 kg)',   44.90,  50, 'semilla'),
  ('40', 'Miel de abeja (500 g)',      95.00,  15, 'semilla');

-- Copia a la base de lectura (CQRS). La aplicación también lo hace sola
-- al arrancar con SincronizadorLectura; esto solo adelanta la copia.
INSERT INTO tienda_v2_lectura.producto_lectura (id, codigo, nombre, precio, cantidad)
  SELECT id, codigo, nombre, precio, cantidad FROM tienda_v2.producto
  ON DUPLICATE KEY UPDATE codigo = VALUES(codigo), nombre = VALUES(nombre),
                          precio = VALUES(precio), cantidad = VALUES(cantidad);
