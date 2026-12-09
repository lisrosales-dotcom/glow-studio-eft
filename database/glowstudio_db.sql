DROP DATABASE IF EXISTS glowstudio_db;
CREATE DATABASE glowstudio_db;
USE glowstudio_db;

CREATE TABLE clientes (
                          rut		VARCHAR(10)	NOT NULL,
                          nombre	VARCHAR(80)	NOT NULL,
                          telefono CHAR(9)	NOT NULL,
                          CONSTRAINT pk_clientes PRIMARY KEY (rut)
);

CREATE TABLE servicios (
                           codigo			CHAR(6)		NOT NULL,
                           tipo			VARCHAR(20)	NOT NULL,
                           nombre_servicio	VARCHAR(40)	NOT NULL,
                           profesional		VARCHAR(40)	NOT NULL,
                           bloques			INT 		NOT NULL,
                           estado			VARCHAR(20)	NOT NULL,
                           rut_cliente		VARCHAR(10)	NOT NULL,
                           PRIMARY KEY (codigo),
                           FOREIGN KEY (rut_cliente) REFERENCES clientes (rut) ON DELETE CASCADE
);

CREATE TABLE serv_facial (
                             codigo		VARCHAR(6)		NOT NULL,
                             tipo_piel	VARCHAR(10)		NOT NULL,
                             pasos		INT				NOT NULL,
                             PRIMARY KEY	(codigo),
                             FOREIGN KEY	(codigo) REFERENCES servicios (codigo)	ON DELETE CASCADE
);

CREATE TABLE serv_manicura (
                               codigo				VARCHAR(6)		NOT NULL,
                               zona				VARCHAR(10)		NOT NULL,
                               diseno_artistico	BOOLEAN			NOT NULL,
                               PRIMARY KEY (codigo),
                               FOREIGN KEY (codigo) REFERENCES servicios (codigo) ON DELETE CASCADE
);

CREATE TABLE serv_peluqueria (
                                 codigo		VARCHAR(6)		NOT NULL,
                                 tecnica		VARCHAR(20)		NOT NULL,
                                 largo_cabello	VARCHAR(15)	NOT NULL,
                                 PRIMARY KEY	(codigo),
                                 FOREIGN KEY	(codigo) REFERENCES servicios (codigo) ON DELETE CASCADE
);

INSERT INTO clientes (rut, nombre, telefono)	VALUES
                                                    ('15111222-3', 'Camila Herrera', '987112233'),
                                                    ('18444555-K', 'Fernanda Morales', '956779988'),
                                                    ('20334567-0', 'Josefina Araya', '985439977');

INSERT INTO servicios (codigo, tipo, nombre_servicio, profesional, bloques, estado, rut_cliente) 	VALUES
                                                                                                        ('M-0001', 'MANICURA', 'Manicura semipermanente', 'Daniela Soto', 2, 'AGENDADO', '15111222-3'),
                                                                                                        ('F-0001', 'FACIAL', 'Limpieza facial profunda', 'Paula Vegara', 3, 'EN_ATENCION', '18444555-K'),
                                                                                                        ('P-0001', 'PELUQUERIA', 'Balayage', 'Ignacia Rivas', 6, 'FINALIZADO', '20334567-0'),
                                                                                                        ('P-0002', 'PELUQUERIA', 'Corte y peinado', 'Ignacia Rivas', 2, 'AGENDADO', '20334567-0');

INSERT INTO serv_manicura (codigo, zona, diseno_artistico)	VALUES
    ('M-0001', 'MANOS', TRUE);

INSERT INTO serv_facial (codigo, tipo_piel, pasos) VALUES
    ('F-0001', 'MIXTA', 8);

INSERT INTO serv_peluqueria (codigo, tecnica, largo_cabello)	VALUES
                                                                    ('P-0001', 'COLOR', 'LARGO'),
                                                                    ('P-0002', 'CORTE', 'MEDIO');