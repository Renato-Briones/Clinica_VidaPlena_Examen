-- =====================================================================
-- Clínica VidaPlena - Base de datos (MySQL 8)
-- Crea la base de datos clinica_vidaplena, sus tablas y los datos iniciales.
-- Ejecuta el script completo.
-- =====================================================================

DROP DATABASE IF EXISTS clinica_vidaplena;
CREATE DATABASE clinica_vidaplena CHARACTER SET utf8mb4 COLLATE utf8mb4_spanish_ci;
USE clinica_vidaplena;

-- Catálogo de previsiones
CREATE TABLE tipo_prevision (
                                id_prevision  INT          NOT NULL,
                                descripcion   VARCHAR(30)  NOT NULL,
                                CONSTRAINT pk_tipo_prevision PRIMARY KEY (id_prevision),
                                CONSTRAINT uq_tipo_prevision_descripcion UNIQUE (descripcion)
);

-- Registros clínicos de pacientes.
-- tramo_fonasa se usa solo para Fonasa;
-- nombre_isapre se usa solo para Isapre.
CREATE TABLE paciente (
                          codigo_ficha          VARCHAR(20)   NOT NULL,
                          id_prevision          INT           NOT NULL,
                          nombre_paciente       VARCHAR(80)   NOT NULL,
                          apellido_paciente     VARCHAR(80)   NOT NULL,
                          anio_nacimiento       INT           NOT NULL,
                          peso_kg               DECIMAL(5,2)  NOT NULL,
                          tipo_atencion         VARCHAR(30)   NOT NULL,
                          estado_atencion       VARCHAR(30)   NOT NULL DEFAULT 'Admitido',
                          nomresponsable       VARCHAR(80)   NOT NULL,
                          rutresponsable       VARCHAR(15)   NOT NULL,
                          #telefonoresponsable  INT           NOT NULL,
                          tramo_fonasa          VARCHAR(10)   NULL,
                          nombre_isapre         VARCHAR(80)   NULL,
                          dias_hospitalizacion  INT           NOT NULL DEFAULT 0,
                          nivel_urgencia        VARCHAR(20)   NOT NULL,
                          hospitalizado         BOOLEAN       NOT NULL DEFAULT FALSE,
                          CONSTRAINT pk_paciente PRIMARY KEY (codigo_ficha),
                          CONSTRAINT fk_paciente_prevision FOREIGN KEY (id_prevision) REFERENCES tipo_prevision (id_prevision),
                          CONSTRAINT ck_paciente_anio_nacimiento CHECK (anio_nacimiento BETWEEN 1920 AND 2026),
                          CONSTRAINT ck_paciente_peso_kg CHECK (peso_kg >= 0),
                          CONSTRAINT ck_paciente_tipo_atencion CHECK (tipo_atencion IN ('Consulta', 'Procedimiento', 'Cirugía')),
                          CONSTRAINT ck_paciente_estado_atencion CHECK (estado_atencion IN ('Admitido', 'En consulta', 'En procedimiento', 'En cirugía', 'Alta médica', 'Egresado')),
                          CONSTRAINT ck_paciente_dias_hospitalizacion CHECK (dias_hospitalizacion BETWEEN 0 AND 30),
                          CONSTRAINT ck_paciente_nivel_urgencia CHECK (nivel_urgencia IN ('Baja', 'Media', 'Alta'))
);

-- Datos iniciales de catálogo
INSERT INTO tipo_prevision (id_prevision, descripcion) VALUES (1, 'Fonasa');
INSERT INTO tipo_prevision (id_prevision, descripcion) VALUES (2, 'Isapre');