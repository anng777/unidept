-- =====================================================================
-- Reemplaza las fotos de ejemplo (picsum) por imagenes locales reales
-- ubicadas en src/main/resources/static/img/
--   Departamentos: dep1..dep7.jpg
--   Habitaciones : hab1..hab9.jpg
-- URL publica (context-path = /unidept): /unidept/img/<archivo>
-- =====================================================================
USE unidept;

-- Quita las imagenes anteriores
DELETE FROM imagenes_alojamiento;

-- ---- DEPARTAMENTOS (ids 2, 4, 6, 9, 12) -- cada uno con 3 fotos rotando dep1..dep7 ----
INSERT INTO imagenes_alojamiento (id_alojamiento, url_imagen) VALUES
(2,  '/unidept/img/dep1.jpg'), (2,  '/unidept/img/dep2.jpg'), (2,  '/unidept/img/dep3.jpg'),
(4,  '/unidept/img/dep4.jpg'), (4,  '/unidept/img/dep5.jpg'), (4,  '/unidept/img/dep6.jpg'),
(6,  '/unidept/img/dep7.jpg'), (6,  '/unidept/img/dep1.jpg'), (6,  '/unidept/img/dep2.jpg'),
(9,  '/unidept/img/dep3.jpg'), (9,  '/unidept/img/dep4.jpg'), (9,  '/unidept/img/dep5.jpg'),
(12, '/unidept/img/dep6.jpg'), (12, '/unidept/img/dep7.jpg'), (12, '/unidept/img/dep1.jpg');

-- ---- HABITACIONES (ids 1, 3, 5, 7, 8, 10, 11, 13) -- cada una con 3 fotos rotando hab1..hab9 ----
INSERT INTO imagenes_alojamiento (id_alojamiento, url_imagen) VALUES
(1,  '/unidept/img/hab1.jpg'),  (1,  '/unidept/img/hab2.jpg'),  (1,  '/unidept/img/hab3.jpg'),
(3,  '/unidept/img/hab4.jpg'),  (3,  '/unidept/img/hab5.jpg'),  (3,  '/unidept/img/hab6.jpg'),
(5,  '/unidept/img/hab7.jpg'),  (5,  '/unidept/img/hab8.jpg'),  (5,  '/unidept/img/hab9.jpg'),
(7,  '/unidept/img/hab1.jpg'),  (7,  '/unidept/img/hab3.jpg'),  (7,  '/unidept/img/hab5.jpg'),
(8,  '/unidept/img/hab2.jpg'),  (8,  '/unidept/img/hab4.jpg'),  (8,  '/unidept/img/hab6.jpg'),
(10, '/unidept/img/hab7.jpg'),  (10, '/unidept/img/hab1.jpg'),  (10, '/unidept/img/hab9.jpg'),
(11, '/unidept/img/hab8.jpg'),  (11, '/unidept/img/hab2.jpg'),  (11, '/unidept/img/hab6.jpg'),
(13, '/unidept/img/hab3.jpg'),  (13, '/unidept/img/hab9.jpg'),  (13, '/unidept/img/hab5.jpg');
