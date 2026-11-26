-- ============================================================
-- Zelda: Oorina of Time - Base de datos MySQL
-- ============================================================

CREATE DATABASE IF NOT EXISTS zelda_oot
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE zelda_oot;

-- ----------------------------------------------------------
-- 1. Tabla: regiones
--    Representa las grandes zonas del mundo de Hyrule.
-- ----------------------------------------------------------
CREATE TABLE regiones (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    descripcion TEXT
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 2. Tabla: mazmorras
--    Cada mazmorra pertenece a una región (1:N).
-- ----------------------------------------------------------
CREATE TABLE mazmorras (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL,
    jefe        VARCHAR(100) NOT NULL,
    objeto      VARCHAR(100) NOT NULL,
    region_id   INT NOT NULL,
    FOREIGN KEY (region_id)
        REFERENCES regiones(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 3. Tabla: objetos
--    Ítems que se pueden encontrar en mazmorras.
-- ----------------------------------------------------------
CREATE TABLE objetos (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(100) NOT NULL UNIQUE,
    tipo        VARCHAR(50)  NOT NULL,  -- 'llave', 'corazon', 'item', 'medicina'
    descripcion TEXT
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 4. Tabla: mazmorra_objetos (tabla intermedia N:M)
--    Una mazmorra tiene varios objetos, y un objeto puede
--    estar en varias mazmorras (ej. llaves, corazones).
-- ----------------------------------------------------------
CREATE TABLE mazmorra_objetos (
    mazmorra_id INT NOT NULL,
    objeto_id   INT NOT NULL,
    cantidad    INT NOT NULL DEFAULT 1,
    PRIMARY KEY (mazmorra_id, objeto_id),
    FOREIGN KEY (mazmorra_id)
        REFERENCES mazmorras(id)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    FOREIGN KEY (objeto_id)
        REFERENCES objetos(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ----------------------------------------------------------
-- 5. Canciones de la Ocarina y puntuaciones
-- ----------------------------------------------------------
CREATE TABLE ocarina_canciones (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nombre      VARCHAR(80) NOT NULL UNIQUE,
    descripcion VARCHAR(255) NOT NULL,
    secuencia   VARCHAR(120) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE ocarina_puntuaciones (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    jugador     VARCHAR(30) NOT NULL,
    cancion_id  INT NOT NULL,
    puntuacion  TINYINT UNSIGNED NOT NULL,
    creado_en   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_ocarina_puntuaciones (puntuacion, creado_en),
    FOREIGN KEY (cancion_id)
        REFERENCES ocarina_canciones(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO ocarina_canciones (nombre, descripcion, secuencia) VALUES
('Nana de Zelda', 'Una melodía real que abre puertas y evoca a la princesa.', 'izquierda,arriba,derecha,izquierda,arriba,derecha'),
('Canción de Epona', 'Una tonada sencilla para llamar a tu fiel compañera.', 'arriba,izquierda,derecha,arriba,izquierda,derecha'),
('Canción de Saria', 'El alegre saludo de Saria desde el Bosque Kokiri.', 'abajo,derecha,izquierda,abajo,derecha,izquierda'),
('Canción del Sol', 'Un canto que hace alternar el día y la noche.', 'derecha,abajo,arriba,derecha,abajo,arriba'),
('Canción del Tiempo', 'El canto ancestral de la familia real de Hyrule.', 'derecha,a,abajo,derecha,a,abajo'),
('Canción de las Tormentas', 'Una melodía misteriosa que convoca lluvia y truenos.', 'a,abajo,arriba,a,abajo,arriba');

-- ============================================================
-- DATOS DE PRUEBA
-- ============================================================

-- ---------- Regiones ----------
INSERT INTO regiones (nombre, descripcion) VALUES
('Hyrule Field',       'La gran llanura central del reino de Hyrule.'),
('Desierto de Gerudo', 'Vasto desierto al norte de Hyrule.'),
('Montaña Death Mountain', 'Volcán al este, hogar de los Gorons.'),
('Zona de la Perdición',   'Antiguo laboratorio al sur, cubierto de moho.'),
('Bosque de Kolos',    'Densa selva al suroeste, hogar de los Kokiris.'),
('Lago Hylia',         'Gran lago al oeste de Hyrule Field.');

-- ---------- Mazmorras (1:N con regiones) ----------
INSERT INTO mazmorras (nombre, jefe, objeto, region_id) VALUES
('Deku Tree',              'Queen Gohma',       'Deku Seed',     5),
('Dodongo''s Cavern',      'King Dodongo',      'Bomb''s Medal',  3),
('Jabu-Jabu''s Belly',     'Barinade',          'Silver Scale',   1),
('Forest Temple',          'Phantom Ganon',     'Fairy Bow',      5),
('Fire Temple',            'Volvagia',          'Megaton Hammer', 3),
('Water Temple',           'Morpha',            'Longshot',       6),
('Shadow Temple',          'Bongo Bongo',       'Mirror Shield',  4),
('Spirit Temple',          'Twinrova',          'Mirror Shard',   2),
('Gerudo''s Fortress',     'No boss',           'Geron Junction', 2),
('Thieves'' Town',         'Mask of Truth',     'Iron Knuckle',   1);

-- ---------- Objetos ----------
INSERT INTO objetos (nombre, tipo, descripcion) VALUES
('Deku Seed',       'item',     'Semilla usada con la Deku Bow.'),
('Bomb''s Medal',   'item',     'Medalla otorgada por Defun.'),
('Silver Scale',    'item',     'Escama que permite bucear en aguas profundas.'),
('Fairy Bow',       'item',     'Arco que dispara flechas mágicas.'),
('Megaton Hammer',  'item',     'Martillo capaz de destruir rocas.'),
('Longshot',        'item',     'Bocina extendida para alcanzar enemigos lejanos.'),
('Mirror Shield',   'item',     'Escudo que refleja luz y magia.'),
('Mirror Shard',    'item',     'Fragmento del espejo sagrado.'),
('Heart Container', 'corazon',  'Aumenta permanentemente la vida de Link.'),
('Piece of Heart',  'corazon',  '4 piezas forman un Heart Container.'),
('Boss Key',        'llave',    'Llave maestra para la sala del jefe.'),
('Map',             'item',     'Mapa de la mazmorra.'),
('Compass',         'item',     'Brújula que muestra jefes y cofres.'),
('Blue Potion',     'medicina', 'Restaura toda la magia.'),
('Green Potion',    'medicina', 'Restaura toda la vida.');

-- ---------- Mazmorra-Objetos (N:M) ----------
-- Deku Tree
INSERT INTO mazmorra_objetos (mazmorra_id, objeto_id, cantidad) VALUES
(1, 9, 1),   -- Heart Container
(1, 11, 1),  -- Boss Key
(1, 12, 1),  -- Map
(1, 13, 1),  -- Compass
(1, 8, 4),   -- Piece of Heart x4

-- Dodongo's Cavern
(2, 9, 1),
(2, 11, 1),
(2, 12, 1),
(2, 13, 1),
(2, 8, 3),
(2, 14, 2),  -- Blue Potion x2

-- Jabu-Jabu's Belly
(3, 9, 1),
(3, 11, 1),
(3, 12, 1),
(3, 13, 1),
(3, 8, 4),
(3, 15, 3),  -- Green Potion x3

-- Forest Temple
(4, 9, 1),
(4, 11, 1),
(4, 12, 1),
(4, 13, 1),
(4, 8, 5),

-- Fire Temple
(5, 9, 1),
(5, 11, 1),
(5, 12, 1),
(5, 13, 1),
(5, 8, 4),

-- Water Temple
(6, 9, 1),
(6, 11, 1),
(6, 12, 1),
(6, 13, 1),
(6, 8, 6),

-- Shadow Temple
(7, 9, 1),
(7, 11, 1),
(7, 12, 1),
(7, 13, 1),
(7, 8, 4),

-- Spirit Temple
(8, 9, 1),
(8, 11, 1),
(8, 12, 1),
(8, 13, 1),
(8, 8, 5);
