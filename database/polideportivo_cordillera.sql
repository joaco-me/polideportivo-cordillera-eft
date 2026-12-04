CREATE DATABASE IF NOT EXISTS polideportivo_cordillera
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE polideportivo_cordillera;

CREATE TABLE IF NOT EXISTS equipo (
    id_equipo INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL UNIQUE,
    rama VARCHAR(15) NOT NULL,
    delegado VARCHAR(80) NOT NULL,
    telefono CHAR(9) NOT NULL
);

CREATE TABLE IF NOT EXISTS reserva (
    codigo VARCHAR(10) PRIMARY KEY,
    tipo VARCHAR(25) NOT NULL,
    fecha DATE NOT NULL,
    hora_inicio TIME NOT NULL,
    duracion_horas INT NOT NULL,
    estado VARCHAR(20) NOT NULL,
    id_equipo INT NOT NULL,
    CONSTRAINT fk_reserva_equipo FOREIGN KEY (id_equipo)
        REFERENCES equipo(id_equipo)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS entrenamiento (
    codigo_reserva VARCHAR(10) PRIMARY KEY,
    numero_jugadores INT NOT NULL,
    nivel_grupo VARCHAR(20) NOT NULL,
    CONSTRAINT fk_entrenamiento_reserva FOREIGN KEY (codigo_reserva)
        REFERENCES reserva(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS partido_amistoso (
    codigo_reserva VARCHAR(10) PRIMARY KEY,
    categoria VARCHAR(15) NOT NULL,
    sets_disputar INT NOT NULL,
    CONSTRAINT fk_partido_reserva FOREIGN KEY (codigo_reserva)
        REFERENCES reserva(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS torneo (
    codigo_reserva VARCHAR(10) PRIMARY KEY,
    equipos_inscritos INT NOT NULL,
    canchas_utilizadas INT NOT NULL,
    CONSTRAINT fk_torneo_reserva FOREIGN KEY (codigo_reserva)
        REFERENCES reserva(codigo)
        ON UPDATE CASCADE
        ON DELETE CASCADE
);

INSERT INTO equipo (nombre, rama, delegado, telefono) VALUES
('Club Andes Voley', 'Mixto', 'Camila Paredes', '987654321'),
('Halcones Cordillera', 'Varones', 'Matias Rojas', '912345678'),
('Estrella del Sur', 'Damas', 'Valentina Soto', '956781234');

INSERT INTO reserva (codigo, tipo, fecha, hora_inicio, duracion_horas, estado, id_equipo) VALUES
('VB-0001', 'Entrenamiento', '2026-12-05', '18:00:00', 2, 'Solicitada', 1),
('VB-0002', 'Partido amistoso', '2026-12-06', '20:00:00', 2, 'Confirmada', 2),
('VB-0003', 'Torneo', '2026-12-12', '09:00:00', 5, 'Jugada', 3);

INSERT INTO entrenamiento (codigo_reserva, numero_jugadores, nivel_grupo) VALUES
('VB-0001', 14, 'Avanzado');

INSERT INTO partido_amistoso (codigo_reserva, categoria, sets_disputar) VALUES
('VB-0002', 'Varones', 5);

INSERT INTO torneo (codigo_reserva, equipos_inscritos, canchas_utilizadas) VALUES
('VB-0003', 8, 2);
