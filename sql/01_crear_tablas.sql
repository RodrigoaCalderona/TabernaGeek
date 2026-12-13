SET NAMES utf8mb4;
USE tabernageek;

CREATE TABLE IF NOT EXISTS cliente (
    id        INT         NOT NULL AUTO_INCREMENT,
    rut       VARCHAR(12) NOT NULL,
    nombre    VARCHAR(60) NOT NULL,
    telefono  CHAR(9)     NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_cliente_rut      UNIQUE (rut),
    CONSTRAINT chk_cliente_nombre  CHECK (CHAR_LENGTH(TRIM(nombre)) >= 3),
    CONSTRAINT chk_cliente_telefono CHECK (CHAR_LENGTH(telefono) = 9)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS videojuego (
    id                  INT         NOT NULL AUTO_INCREMENT,
    codigo              VARCHAR(10) NOT NULL,
    titulo              VARCHAR(60) NOT NULL,
    editorial           VARCHAR(40) NOT NULL,
    anio_lanzamiento    INT         NOT NULL,
    piezas              INT         NOT NULL,
    estado              VARCHAR(15) NOT NULL,
    cliente_id          INT         NOT NULL,
    plataforma          VARCHAR(15) NOT NULL,
    clasificacion_edad  VARCHAR(5)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_videojuego_codigo  UNIQUE (codigo),
    CONSTRAINT fk_videojuego_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT chk_videojuego_titulo    CHECK (CHAR_LENGTH(TRIM(titulo)) >= 2),
    CONSTRAINT chk_videojuego_editorial CHECK (CHAR_LENGTH(TRIM(editorial)) >= 2),
    CONSTRAINT chk_videojuego_anio      CHECK (anio_lanzamiento BETWEEN 1970 AND 2100),
    CONSTRAINT chk_videojuego_piezas    CHECK (piezas BETWEEN 1 AND 500),
    CONSTRAINT chk_videojuego_estado    CHECK (estado IN ('Arrendado', 'En revisión', 'Disponible', 'Dado de baja')),
    CONSTRAINT chk_videojuego_plataforma    CHECK (plataforma IN ('PlayStation', 'Xbox', 'Nintendo', 'PC')),
    CONSTRAINT chk_videojuego_clasificacion CHECK (clasificacion_edad IN ('E', 'E10+', 'T', 'M'))
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS juego_mesa (
    id                INT         NOT NULL AUTO_INCREMENT,
    codigo            VARCHAR(10) NOT NULL,
    titulo            VARCHAR(60) NOT NULL,
    editorial         VARCHAR(40) NOT NULL,
    anio_lanzamiento  INT         NOT NULL,
    piezas            INT         NOT NULL,
    estado            VARCHAR(15) NOT NULL,
    cliente_id        INT         NOT NULL,
    min_jugadores     INT         NOT NULL,
    duracion_min      INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_juego_mesa_codigo  UNIQUE (codigo),
    CONSTRAINT fk_juego_mesa_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT chk_juego_mesa_titulo    CHECK (CHAR_LENGTH(TRIM(titulo)) >= 2),
    CONSTRAINT chk_juego_mesa_editorial CHECK (CHAR_LENGTH(TRIM(editorial)) >= 2),
    CONSTRAINT chk_juego_mesa_anio      CHECK (anio_lanzamiento BETWEEN 1970 AND 2100),
    CONSTRAINT chk_juego_mesa_piezas    CHECK (piezas BETWEEN 1 AND 500),
    CONSTRAINT chk_juego_mesa_estado    CHECK (estado IN ('Arrendado', 'En revisión', 'Disponible', 'Dado de baja')),
    CONSTRAINT chk_juego_mesa_jugadores CHECK (min_jugadores BETWEEN 1 AND 8),
    CONSTRAINT chk_juego_mesa_duracion  CHECK (duracion_min BETWEEN 15 AND 300)
) ENGINE = InnoDB;

CREATE TABLE IF NOT EXISTS consola_accesorio (
    id                 INT         NOT NULL AUTO_INCREMENT,
    codigo             VARCHAR(10) NOT NULL,
    titulo             VARCHAR(60) NOT NULL,
    editorial          VARCHAR(40) NOT NULL,
    anio_lanzamiento   INT         NOT NULL,
    piezas             INT         NOT NULL,
    estado             VARCHAR(15) NOT NULL,
    cliente_id         INT         NOT NULL,
    tipo_equipo        VARCHAR(25) NOT NULL,
    condicion_energia  VARCHAR(10) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_consola_codigo  UNIQUE (codigo),
    CONSTRAINT fk_consola_cliente FOREIGN KEY (cliente_id) REFERENCES cliente (id),
    CONSTRAINT chk_consola_titulo    CHECK (CHAR_LENGTH(TRIM(titulo)) >= 2),
    CONSTRAINT chk_consola_editorial CHECK (CHAR_LENGTH(TRIM(editorial)) >= 2),
    CONSTRAINT chk_consola_anio      CHECK (anio_lanzamiento BETWEEN 1970 AND 2100),
    CONSTRAINT chk_consola_piezas    CHECK (piezas BETWEEN 1 AND 500),
    CONSTRAINT chk_consola_estado    CHECK (estado IN ('Arrendado', 'En revisión', 'Disponible', 'Dado de baja')),
    CONSTRAINT chk_consola_tipo      CHECK (tipo_equipo IN ('Consola portátil', 'Control adicional', 'Set electrónico de mesa')),
    CONSTRAINT chk_consola_condicion CHECK (condicion_energia IN ('Excelente', 'Buena', 'Baja'))
) ENGINE = InnoDB;

REVOKE ALL PRIVILEGES ON tabernageek.* FROM 'tabernageek_app'@'%';
GRANT SELECT, INSERT, UPDATE, DELETE ON tabernageek.* TO 'tabernageek_app'@'%';
