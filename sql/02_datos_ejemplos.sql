SET NAMES utf8mb4;
USE tabernageek;-- Datos ficticios (RUT y teléfonos inventados). Los id van explícitos
  para poder-- enlazar las tablas hijas sin subconsultas.
INSERT INTO cliente (id, rut, nombre, telefono) VALUES
  (1, '12345678-5', 'Camila Rojas Soto', '987650001'),
  (2, '11111111-1', 'Diego Fuentes Mora', '987650002'),
  (3, '22222222-2', 'Valentina Araya Pino', '987650003'),
  (4, '33333333-3', 'Matias Lagos Vera', '987650004'),
  (5, '44444444-4', 'Fernanda Pizarro Leiva','987650005');
INSERT INTO item_ludico (id, codigo, titulo, editorial,
                         anio_lanzamiento, piezas, estado, cliente_id) VALUES
        (1, 'VID101', 'Halo Infinite', '343 Industries', 2021, 1, 'ARRENDADO', 1),
        (2, 'JMES12', 'Gloomhaven', 'Cephalofair Games', 2017, 300,'ARRENDADO', 1),
        (3, 'CON204', 'Nintendo Switch OLED', 'Nintendo', 2021, 4,'ARRENDADO', 1),
        (4, 'VJ2045', 'Hades', 'Supergiant Games', 2020, 1, 'ARRENDADO', 2),
        (5, 'JMES07', 'Catan', 'Kosmos', 1995, 120, 'ARRENDADO', 2),
        (6, 'VID205', 'Super Mario Bros Wonder', 'Nintendo', 2023, 1, 'DISPONIBLE', 3),
        (7, 'CON310', 'Control DualSense', 'Sony', 2020, 1, 'EN_REVISION',3),
        (8, 'JMES33', 'Pandemic', 'Z-Man Games', 2008, 150, 'DISPONIBLE', 4),
        (9, 'VJ3012', 'Resident Evil 4', 'Capcom', 2023, 1, 'ARRENDADO', 4),
        (10, 'AC1020', 'Set de dados electronicos','Particula', 2019, 6, 'DADO_DE_BAJA', 5);
INSERT INTO videojuego (item_id, plataforma, clasificacion_edad) VALUES
                                                                     (1, 'XBOX', 'M'),
                                                                     (4, 'PC', 'T'),
                                                                     (6, 'NINTENDO', 'E'),
                                                                     (9, 'PLAYSTATION', 'M');
INSERT INTO juego_mesa (item_id, min_jugadores, duracion_min) VALUES
                                                                  (2, 1, 150),
                                                                  (5, 3, 90),
                                                                  (8, 2, 45);
INSERT INTO consola_accesorio (item_id, tipo_equipo, condicion_energia)
VALUES
    (3, 'CONSOLA_PORTATIL', 'EXCELENTE'),
    (7, 'CONTROL_ADICIONAL', 'BUENA'),
    (10, 'SET_ELECTRONICO_MESA', 'BAJA');
PASO 3 - pom.xml (DRIVER) Y module-info.jav