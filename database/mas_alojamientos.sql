-- =====================================================================
-- Mas alojamientos de ejemplo (ids 14 a 25)
-- Reparten oferta en universidades que hoy no tenian anuncios:
-- URP, UCV Ate, UTP Lima Norte / Este / Sur, UPN, mas PUCP/UNMSM/UPC/UNI/USIL
-- Coordenadas cercanas (aprox. 300-900 m) a la universidad de referencia.
-- Fotos: reutilizan las imagenes locales dep1..dep7 / hab1..hab9.
-- =====================================================================
USE unidept;

INSERT INTO alojamientos
(id_arrendador, titulo, descripcion, tipo, precio_mensual, direccion, distrito, latitud, longitud, capacidad, amoblado, wifi, admite_roommates, admite_mascotas, estado_publicacion, disponible) VALUES
-- Cerca a URP (Univ. Ricardo Palma) - Surco
(3, 'Habitacion amoblada cerca a la URP', 'Habitacion individual con wifi, a pocas cuadras de la Universidad Ricardo Palma.', 'HABITACION', 620.00, 'Cerca de la URP', 'Santiago de Surco', -12.1302, -76.9775, 1, TRUE, TRUE, FALSE, FALSE, 'APROBADA', TRUE),
(4, 'Departamento para 2 estudiantes cerca a la URP', 'Departamento con 2 dormitorios, ideal para compartir entre estudiantes de la URP.', 'DEPARTAMENTO', 1350.00, 'Calle Los Rosales, cerca a la URP', 'Santiago de Surco', -12.1335, -76.9812, 2, TRUE, TRUE, TRUE, TRUE, 'APROBADA', TRUE),
-- Cerca a UCV Campus Ate
(3, 'Cuarto economico cerca a la UCV Ate', 'Habitacion sencilla y economica, cerca al campus Ate de la UCV.', 'HABITACION', 470.00, 'Av. Central, cerca a la UCV', 'Ate', -12.0251, -76.9082, 1, FALSE, TRUE, FALSE, FALSE, 'APROBADA', TRUE),
(4, 'Departamento para compartir cerca a la UCV', 'Departamento de 3 dormitorios para compartir, cerca a la UCV Ate.', 'DEPARTAMENTO', 1250.00, 'Jr. Los Pinos, cerca a la UCV', 'Ate', -12.0210, -76.9131, 3, TRUE, TRUE, TRUE, FALSE, 'APROBADA', TRUE),
-- Cerca a UTP Lima Norte (Los Olivos)
(3, 'Habitacion cerca a UTP Lima Norte', 'Habitacion amoblada, wifi incluido, cerca a la sede Lima Norte de la UTP.', 'HABITACION', 540.00, 'Av. Universitaria, cerca a UTP Los Olivos', 'Los Olivos', -11.9548, -77.0680, 1, TRUE, TRUE, FALSE, TRUE, 'APROBADA', TRUE),
(4, 'Departamento cerca a UTP Lima Norte', 'Departamento de 2 dormitorios, a minutos de la UTP sede Lima Norte.', 'DEPARTAMENTO', 1150.00, 'Calle Las Palmeras, cerca a UTP Los Olivos', 'Los Olivos', -11.9505, -77.0725, 2, TRUE, TRUE, TRUE, FALSE, 'APROBADA', TRUE),
-- Cerca a UTP Lima Este (San Juan de Lurigancho)
(3, 'Cuarto cerca a UTP Lima Este', 'Habitacion sencilla, ambiente tranquilo, cerca a la UTP sede Lima Este.', 'HABITACION', 500.00, 'Av. El Sol, cerca a UTP SJL', 'San Juan de Lurigancho', -11.9855, -77.0118, 1, FALSE, TRUE, FALSE, FALSE, 'APROBADA', TRUE),
-- Cerca a UTP Lima Sur (Villa El Salvador)
(4, 'Habitacion cerca a UTP Lima Sur', 'Habitacion amoblada cerca a la UTP sede Lima Sur.', 'HABITACION', 480.00, 'Av. Revolucion, cerca a UTP VES', 'Villa El Salvador', -12.1915, -76.9745, 1, TRUE, TRUE, FALSE, FALSE, 'APROBADA', TRUE),
-- Cerca a UPN Lima Centro (Brena)
(3, 'Departamento cerca a UPN Brena', 'Departamento de 2 dormitorios a pocas cuadras de la UPN Lima Centro.', 'DEPARTAMENTO', 1200.00, 'Av. Brasil, cerca a UPN', 'Brena', -12.0605, -77.0610, 2, TRUE, TRUE, TRUE, FALSE, 'APROBADA', TRUE),
-- Cerca a PUCP
(4, 'Habitacion premium cerca a la PUCP', 'Habitacion amoblada de estreno, con escritorio, cerca a la PUCP.', 'HABITACION', 780.00, 'Av. Universitaria, cerca a la PUCP', 'San Miguel', -12.0670, -77.0785, 1, TRUE, TRUE, FALSE, TRUE, 'APROBADA', TRUE),
-- Cerca a UNI (pendiente, para que el admin lo apruebe)
(3, 'Cuarto nuevo cerca a la UNI', 'Habitacion recien publicada, cerca al campus de la UNI.', 'HABITACION', 560.00, 'Av. Tupac Amaru, cerca a la UNI', 'Rimac', -12.0255, -77.0510, 1, TRUE, TRUE, FALSE, FALSE, 'PENDIENTE', TRUE),
-- Cerca a USIL (pendiente)
(4, 'Departamento moderno cerca a la USIL', 'Departamento de estreno cerca a la USIL, ideal para 2 estudiantes.', 'DEPARTAMENTO', 1500.00, 'Av. La Fontana, cerca a la USIL', 'La Molina', -12.0750, -76.9535, 2, TRUE, TRUE, TRUE, FALSE, 'PENDIENTE', TRUE);

-- ---------------------------------------------------------------------
-- Fotos para los nuevos alojamientos (3 por cada uno, rotando locales)
-- Se toman los id reales recien insertados por titulo para no depender de numeros.
-- ---------------------------------------------------------------------
INSERT INTO imagenes_alojamiento (id_alojamiento, url_imagen)
SELECT a.id_alojamiento, x.url FROM alojamientos a JOIN (
  SELECT 'Habitacion amoblada cerca a la URP' AS t, '/unidept/img/hab1.jpg' AS url UNION ALL
  SELECT 'Habitacion amoblada cerca a la URP','/unidept/img/hab2.jpg' UNION ALL
  SELECT 'Habitacion amoblada cerca a la URP','/unidept/img/hab3.jpg' UNION ALL
  SELECT 'Departamento para 2 estudiantes cerca a la URP','/unidept/img/dep1.jpg' UNION ALL
  SELECT 'Departamento para 2 estudiantes cerca a la URP','/unidept/img/dep2.jpg' UNION ALL
  SELECT 'Departamento para 2 estudiantes cerca a la URP','/unidept/img/dep3.jpg' UNION ALL
  SELECT 'Cuarto economico cerca a la UCV Ate','/unidept/img/hab4.jpg' UNION ALL
  SELECT 'Cuarto economico cerca a la UCV Ate','/unidept/img/hab5.jpg' UNION ALL
  SELECT 'Cuarto economico cerca a la UCV Ate','/unidept/img/hab6.jpg' UNION ALL
  SELECT 'Departamento para compartir cerca a la UCV','/unidept/img/dep4.jpg' UNION ALL
  SELECT 'Departamento para compartir cerca a la UCV','/unidept/img/dep5.jpg' UNION ALL
  SELECT 'Departamento para compartir cerca a la UCV','/unidept/img/dep6.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Norte','/unidept/img/hab7.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Norte','/unidept/img/hab8.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Norte','/unidept/img/hab9.jpg' UNION ALL
  SELECT 'Departamento cerca a UTP Lima Norte','/unidept/img/dep7.jpg' UNION ALL
  SELECT 'Departamento cerca a UTP Lima Norte','/unidept/img/dep1.jpg' UNION ALL
  SELECT 'Departamento cerca a UTP Lima Norte','/unidept/img/dep2.jpg' UNION ALL
  SELECT 'Cuarto cerca a UTP Lima Este','/unidept/img/hab2.jpg' UNION ALL
  SELECT 'Cuarto cerca a UTP Lima Este','/unidept/img/hab4.jpg' UNION ALL
  SELECT 'Cuarto cerca a UTP Lima Este','/unidept/img/hab6.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Sur','/unidept/img/hab1.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Sur','/unidept/img/hab3.jpg' UNION ALL
  SELECT 'Habitacion cerca a UTP Lima Sur','/unidept/img/hab5.jpg' UNION ALL
  SELECT 'Departamento cerca a UPN Brena','/unidept/img/dep3.jpg' UNION ALL
  SELECT 'Departamento cerca a UPN Brena','/unidept/img/dep5.jpg' UNION ALL
  SELECT 'Departamento cerca a UPN Brena','/unidept/img/dep7.jpg' UNION ALL
  SELECT 'Habitacion premium cerca a la PUCP','/unidept/img/hab8.jpg' UNION ALL
  SELECT 'Habitacion premium cerca a la PUCP','/unidept/img/hab2.jpg' UNION ALL
  SELECT 'Habitacion premium cerca a la PUCP','/unidept/img/hab1.jpg' UNION ALL
  SELECT 'Cuarto nuevo cerca a la UNI','/unidept/img/hab9.jpg' UNION ALL
  SELECT 'Cuarto nuevo cerca a la UNI','/unidept/img/hab7.jpg' UNION ALL
  SELECT 'Cuarto nuevo cerca a la UNI','/unidept/img/hab4.jpg' UNION ALL
  SELECT 'Departamento moderno cerca a la USIL','/unidept/img/dep6.jpg' UNION ALL
  SELECT 'Departamento moderno cerca a la USIL','/unidept/img/dep2.jpg' UNION ALL
  SELECT 'Departamento moderno cerca a la USIL','/unidept/img/dep4.jpg'
) x ON a.titulo = x.t;
