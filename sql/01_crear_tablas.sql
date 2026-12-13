ET NAMES utf8mb4;-- 2.7.2 la base "tabernageek" la crea Docker solo (variable--   MYSQL_DATABASE de docker-compose.yml); aquí solo se selecciona.
USE tabernageek;-- 2.7.3 TABLA cliente. PK = id AUTO_INCREMENT (MySQL asigna el número)
CREATE TABLE IF NOT EXISTS cliente (
                                       id        INT         NOT NULL AUTO_INCREMENT,
                                       rut       VARCHAR(12) NOT NULL,
    nombre    VARCHAR(60) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut      UNIQUE (rut),
    CONSTRAINT chk_cliente_nombre  CHECK (CHAR_LENGTH(TRIM(nombre)) >=
    3),
    CONSTRAINT chk_cliente_telefono CHECK (CHAR_LENGTH(telefono) = 9)
    ) ENGINE = InnoDB;-- 2.7.4 TABLA PADRE item_ludico = lo común de los 3 tipos. UNIQUE(--   codigo) = C5 (código no repetido)
CREATE TABLE IF NOT EXISTS item_ludico (
                                           id                INT         NOT NULL AUTO_INCREMENT,
                                           codigo            VARCHAR(10) NOT NULL,
    titulo            VARCHAR(60) NOT NULL,
    editorial         VARCHAR(40) NOT NULL,
    anio_lanzamiento  INT         NOT NULL,
    piezas            INT         NOT NULL,
    estado            VARCHAR(15) NOT NULL,
    cliente_id        INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_item_codigo   UNIQUE (codigo),
    CONSTRAINT fk_item_cliente  FOREIGN KEY (cliente_id) REFERENCES
    cliente (id),
    CONSTRAINT chk_item_titulo  CHECK (CHAR_LENGTH(TRIM(titulo)) >= 2),
    CONSTRAINT chk_item_editorial CHECK (CHAR_LENGTH(TRIM(editorial))
    >= 2),
    CONSTRAINT chk_item_anio    CHECK (anio_lanzamiento BETWEEN 1970
                                       AND 2100),
    CONSTRAINT chk_item_piezas  CHECK (piezas BETWEEN 1 AND 500),
    CONSTRAINT chk_item_estado  CHECK (estado IN ('ARRENDADO',
                                       'EN_REVISION', 'DISPONIBLE', 'DADO_DE_BAJA'))
    ) ENGINE = InnoDB;-- 2.7.5 TABLA HIJA videojuego. Su PK es item_id y a la vez FK a--   item_ludico(id): una fila hija corresponde a UNA fila padre.
CREATE TABLE IF NOT EXISTS videojuego (
                                          item_id             INT         NOT NULL,
                                          plataforma          VARCHAR(15) NOT NULL,
    clasificacion_edad  VARCHAR(5)  NOT NULL,
    PRIMARY KEY (item_id),
    CONSTRAINT fk_videojuego_item FOREIGN KEY (item_id) REFERENCES
    item_ludico (id) ON DELETE CASCADE,
    CONSTRAINT chk_videojuego_plataforma    CHECK (plataforma IN (
                                                   'PLAYSTATION', 'XBOX', 'NINTENDO', 'PC')),
    CONSTRAINT chk_videojuego_clasificacion CHECK (clasificacion_edad
                                                   IN ('E', 'E10', 'T', 'M'))
    ) ENGINE = InnoDB;-- 2.7.6 TABLA HIJA juego_mesa (jugadores 1 a 8, duración 15 a 300 min:--   mismos rangos que el formulario).
CREATE TABLE IF NOT EXISTS juego_mesa (
                                          item_id         INT NOT NULL,
                                          min_jugadores   INT NOT NULL,
                                          duracion_min    INT NOT NULL,
                                          PRIMARY KEY (item_id),
    CONSTRAINT fk_juego_mesa_item FOREIGN KEY (item_id) REFERENCES
    item_ludico (id) ON DELETE CASCADE,
    CONSTRAINT chk_juego_mesa_jugadores CHECK (min_jugadores BETWEEN 1
                                               AND 8),
    CONSTRAINT chk_juego_mesa_duracion  CHECK (duracion_min BETWEEN 15
                                               AND 300)
    ) ENGINE = InnoDB;-- 2.7.7 TABLA HIJA consola_accesorio (tipo de equipo y condición de--   energía como listas cerradas).
CREATE TABLE IF NOT EXISTS consola_accesorio (
                                                 item_id            INT         NOT NULL,
                                                 tipo_equipo        VARCHAR(25) NOT NULL,
    condicion_energia  VARCHAR(10) NOT NULL,
    PRIMARY KEY (item_id),
    CONSTRAINT fk_consola_item FOREIGN KEY (item_id) REFERENCES
    item_ludico (id) ON DELETE CASCADE,
    CONSTRAINT chk_consola_tipo      CHECK (tipo_equipo IN (
                                            'CONSOLA_PORTATIL', 'CONTROL_ADICIONAL',
                                            'SET_ELECTRONICO_MESA')),
    CONSTRAINT chk_consola_condicion CHECK (condicion_energia IN (
                                            'EXCELENTE', 'BUENA', 'BAJA'))
    ) ENGINE = InnoDB;-- 2.7.8 PERMISOS MÍNIMOS. Docker le da al usuario de la app todos los--   permisos sobre la base; aquí se recortan a lo que la aplicación--   necesita (SELECT, INSERT, UPDATE, DELETE). Nunca DROP ni ALTER.
REVOKE ALL PRIVILEGES ON tabernageek.* FROM 'tabernageek_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON tabernageek.* TO
    'tabernageek_app'@'%';