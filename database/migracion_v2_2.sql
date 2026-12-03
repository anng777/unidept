-- UniDept v2.2: corrige una base de datos YA creada (sin borrar nada).
-- Ejecuta: mysql -u root -p unidept < database/migracion_v2_2.sql
USE unidept;

-- 1) Todos los usuarios verificados
ALTER TABLE usuarios ALTER COLUMN verificado SET DEFAULT TRUE;
UPDATE usuarios SET verificado = TRUE WHERE id_usuario > 0;

-- 2) Coordenadas de universidades (Google Maps)
UPDATE universidades SET nombre = 'Pontificia Universidad Católica del Perú (PUCP)', direccion = 'Av. Universitaria 1801, San Miguel', latitud = -12.0689431, longitud = -77.0801899 WHERE id_universidad = 1;
UPDATE universidades SET nombre = 'Universidad Nacional Mayor de San Marcos (UNMSM)', direccion = 'Av. Germán Amézaga 375, Cercado de Lima', latitud = -12.0575054, longitud = -77.0832951 WHERE id_universidad = 2;
UPDATE universidades SET nombre = 'Universidad Peruana de Ciencias Aplicadas (UPC) - Monterrico', direccion = 'Prolongación Primavera 2390, Santiago de Surco', latitud = -12.104031, longitud = -76.9628998 WHERE id_universidad = 3;
UPDATE universidades SET nombre = 'Universidad de Lima', direccion = 'Av. Javier Prado Este 4600, Santiago de Surco', latitud = -12.0844624, longitud = -76.9713278 WHERE id_universidad = 4;
UPDATE universidades SET nombre = 'Universidad Nacional de Ingeniería (UNI)', direccion = 'Av. Túpac Amaru 210, Rímac', latitud = -12.0238022, longitud = -77.0484059 WHERE id_universidad = 5;
UPDATE universidades SET nombre = 'Universidad Tecnológica del Perú (UTP) - Lima Centro', direccion = 'Av. Petit Thouars 116, Cercado de Lima', latitud = -12.0642955, longitud = -77.0369772 WHERE id_universidad = 6;
UPDATE universidades SET nombre = 'Universidad Tecnológica del Perú (UTP) - Sede Ate', direccion = 'Av. Nicolás Ayllón (Carretera Central), Ate', latitud = -12.013883, longitud = -76.8826046 WHERE id_universidad = 7;
UPDATE universidades SET nombre = 'Universidad Tecnológica del Perú (UTP) - Sede Lima Este (San Juan de Lurigancho)', direccion = 'Av. El Sol 175, San Juan de Lurigancho', latitud = -11.9834505, longitud = -77.0095002 WHERE id_universidad = 8;
UPDATE universidades SET nombre = 'Universidad Tecnológica del Perú (UTP) - Sede Lima Norte (Los Olivos)', direccion = 'Lima Norte, Los Olivos', latitud = -11.9528902, longitud = -77.0701949 WHERE id_universidad = 9;
UPDATE universidades SET nombre = 'Universidad Tecnológica del Perú (UTP) - Sede Lima Sur (Villa El Salvador)', direccion = 'Panamericana Sur km 16, Villa El Salvador', latitud = -12.1938426, longitud = -76.9722809 WHERE id_universidad = 10;
UPDATE universidades SET nombre = 'Universidad Privada del Norte (UPN) - Lima Centro (Breña)', direccion = 'Av. Tingo María 1122, Breña', latitud = -12.0584925, longitud = -77.0587628 WHERE id_universidad = 11;
UPDATE universidades SET nombre = 'Universidad San Ignacio de Loyola (USIL)', direccion = 'Av. La Fontana 750, La Molina', latitud = -12.0729949, longitud = -76.9518403 WHERE id_universidad = 12;
UPDATE universidades SET nombre = 'Universidad Ricardo Palma (URP)', direccion = 'Av. Alfredo Benavides 5440, Santiago de Surco', latitud = -12.1318808, longitud = -76.9797497 WHERE id_universidad = 13;
UPDATE universidades SET nombre = 'Universidad del Pacífico', direccion = 'Av. Gral. Felipe Salaverry 2020, Jesús María', latitud = -12.0840783, longitud = -77.0477826 WHERE id_universidad = 14;
UPDATE universidades SET nombre = 'Universidad César Vallejo (UCV) - Campus Ate', direccion = 'Carretera Central, Ate', latitud = -12.0230866, longitud = -76.9104686 WHERE id_universidad = 15;

-- 3) Alojamientos de ejemplo: se mueven junto con su universidad para conservar la distancia original
UPDATE alojamientos SET latitud = -12.074395, longitud = -77.083409 WHERE id_alojamiento = 1;
UPDATE alojamientos SET latitud = -12.07299, longitud = -77.073022 WHERE id_alojamiento = 2;
UPDATE alojamientos SET latitud = -12.057505, longitud = -77.077318 WHERE id_alojamiento = 3;
UPDATE alojamientos SET latitud = -12.107179, longitud = -76.9629 WHERE id_alojamiento = 4;
UPDATE alojamientos SET latitud = -12.080415, longitud = -76.978496 WHERE id_alojamiento = 5;
UPDATE alojamientos SET latitud = -12.028027, longitud = -77.049978 WHERE id_alojamiento = 6;
UPDATE alojamientos SET latitud = -12.06852, longitud = -77.035404 WHERE id_alojamiento = 7;
UPDATE alojamientos SET latitud = -12.063095, longitud = -76.955859 WHERE id_alojamiento = 8;
UPDATE alojamientos SET latitud = -12.08093, longitud = -77.042208 WHERE id_alojamiento = 9;
UPDATE alojamientos SET latitud = -12.052262, longitud = -77.062442 WHERE id_alojamiento = 10;
UPDATE alojamientos SET latitud = -12.013883, longitud = -76.877088 WHERE id_alojamiento = 11;
UPDATE alojamientos SET latitud = -12.021489, longitud = -76.885436 WHERE id_alojamiento = 12;
UPDATE alojamientos SET latitud = -12.007652, longitud = -76.886283 WHERE id_alojamiento = 13;
UPDATE alojamientos SET direccion = 'Av. Tingo María 1300', distrito = 'Breña', descripcion = 'Habitación sencilla, wifi incluido, cerca de la UPN (Breña).' WHERE id_alojamiento = 10;
