SET NAMES utf8mb4;
USE tabernageek;

INSERT INTO cliente (id, rut, nombre, telefono) VALUES
    (1, '12345678-5', 'Camila Rojas Soto',     '987650001'),
    (2, '11111111-1', 'Diego Fuentes Mora',    '987650002'),
    (3, '22222222-2', 'Valentina Araya Pino',  '987650003'),
    (4, '33333333-3', 'Matias Lagos Vera',     '987650004'),
    (5, '44444444-4', 'Fernanda Pizarro Leiva','987650005');

INSERT INTO videojuego (id, codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, plataforma, clasificacion_edad) VALUES
    (1, 'VID101', 'Halo Infinite',           '343 Industries',   2021, 1, 'Arrendado',  1, 'Xbox',        'M'),
    (2, 'VJ2045', 'Hades',                   'Supergiant Games', 2020, 1, 'Arrendado',  2, 'PC',          'T'),
    (3, 'VID205', 'Super Mario Bros Wonder', 'Nintendo',         2023, 1, 'Disponible', 3, 'Nintendo',    'E'),
    (4, 'VJ3012', 'Resident Evil 4',         'Capcom',           2023, 1, 'Arrendado',  4, 'PlayStation', 'M');

INSERT INTO juego_mesa (id, codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, min_jugadores, duracion_min) VALUES
    (1, 'JMES12', 'Gloomhaven', 'Cephalofair Games', 2017, 300, 'Arrendado',  1, 1, 150),
    (2, 'JMES07', 'Catan',      'Kosmos',            1995, 120, 'Arrendado',  2, 3, 90),
    (3, 'JMES33', 'Pandemic',   'Z-Man Games',       2008, 150, 'Disponible', 4, 2, 45);

INSERT INTO consola_accesorio (id, codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, tipo_equipo, condicion_energia) VALUES
    (1, 'CON204', 'Nintendo Switch OLED',     'Nintendo',  2021, 4, 'Arrendado',    1, 'Consola portátil',        'Excelente'),
    (2, 'CON310', 'Control DualSense',        'Sony',      2020, 1, 'En revisión',  3, 'Control adicional',       'Buena'),
    (3, 'AC1020', 'Set de dados electronicos','Particula', 2019, 6, 'Dado de baja', 5, 'Set electrónico de mesa', 'Baja');
