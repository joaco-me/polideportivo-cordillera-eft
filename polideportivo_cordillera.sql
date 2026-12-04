CREATE
DATABASE IF NOT EXISTS polideportivo_cordillera
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE
polideportivo_cordillera;

-- primera tabla 1 es a muchos.
CREATE TABLE equipo
(
    id_equipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre    VARCHAR(100) NOT NULL UNIQUE,
    rama      VARCHAR(20)  NOT NULL,
    delegado  VARCHAR(100) NOT NULL,
    telefono  CHAR(9)      NOT NULL
);

-- segunda tabla Reserva clase padre abstracta,
CREATE TABLE reserva
(
    codigo         VARCHAR(10) PRIMARY KEY,
    tipo           VARCHAR(30) NOT NULL,
    fecha          DATE        NOT NULL,
    hora_inicio    TIME        NOT NULL,
    duracion_horas INT         NOT NULL,
    estado         VARCHAR(20) NOT NULL,
    id_equipo      INT         NOT NULL,
    CONSTRAINT fk_reserva_equipo
        FOREIGN KEY (id_equipo) REFERENCES equipo (id_equipo)
            ON UPDATE CASCADE
            ON DELETE RESTRICT
);

-- Tercera tabla Entrenamiento subtipo 1
CREATE TABLE entrenamiento
(
    codigo_reserva   VARCHAR(10) PRIMARY KEY,
    numero_jugadores INT         NOT NULL,
    nivel_grupo      VARCHAR(20) NOT NULL,
    CONSTRAINT fk_entrenamiento_reserva
        FOREIGN KEY (codigo_reserva) REFERENCES reserva (codigo)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);

-- cuarta tabla Partido Amistoso subtipo 2
CREATE TABLE partido_amistoso
(
    codigo_reserva VARCHAR(10) PRIMARY KEY,
    categoria      VARCHAR(20) NOT NULL,
    sets_disputar  INT         NOT NULL,
    CONSTRAINT fk_partido_reserva
        FOREIGN KEY (codigo_reserva) REFERENCES reserva (codigo)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);

-- Quinta tabla Torneo subtipo 3
CREATE TABLE torneo
(
    codigo_reserva     VARCHAR(10) PRIMARY KEY,
    equipos_inscritos  INT NOT NULL,
    canchas_utilizadas INT NOT NULL,
    CONSTRAINT fk_torneo_reserva
        FOREIGN KEY (codigo_reserva) REFERENCES reserva (codigo)
            ON UPDATE CASCADE
            ON DELETE CASCADE
);

-- Datos de prueba iniciales (opcionales, utiles para probar la app)
INSERT INTO equipo (nombre, rama, delegado, telefono)
VALUES ('Club Cordillera', 'Mixto', 'Camila Rojas', '987654321'),
       ('Voley Limache', 'Damas', 'Javiera Morales', '912345678');

INSERT INTO reserva (codigo, tipo, fecha, hora_inicio, duracion_horas, estado, id_equipo)
VALUES ('VB-0001', 'Entrenamiento', '2026-12-05', '18:00:00', 2, 'Solicitada', 1),
       ('VB-0002', 'Partido amistoso', '2026-12-06', '20:00:00', 2, 'Confirmada', 2);

INSERT INTO entrenamiento (codigo_reserva, numero_jugadores, nivel_grupo)
VALUES ('VB-0001', 12, 'Avanzado');

INSERT INTO partido_amistoso (codigo_reserva, categoria, sets_disputar)
VALUES ('VB-0002', 'Damas', 5);