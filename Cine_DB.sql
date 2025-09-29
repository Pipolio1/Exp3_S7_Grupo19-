-- Crear la base de datos
CREATE DATABASE IF NOT EXISTS Cine_DB;
USE Cine_DB;

-- Crear la tabla Cartelera
DROP TABLE IF EXISTS Cartelera;
CREATE TABLE Cartelera (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titulo VARCHAR(150) NOT NULL,
    director VARCHAR(50) NOT NULL,
    anio INT NOT NULL,
    duracion INT NOT NULL,
    genero ENUM('Comedia','Drama','Accion','Terror','Ciencia Ficcion','Romance') NOT NULL
);

-- Procedimiento para insertar películas
DELIMITER //
CREATE PROCEDURE sp_insertar_pelicula(
    IN p_titulo VARCHAR(150),
    IN p_director VARCHAR(50),
    IN p_anio INT,
    IN p_duracion INT,
    IN p_genero ENUM('Comedia','Drama','Accion','Terror','Ciencia Ficcion','Romance')
)
BEGIN
    INSERT INTO Cartelera (titulo, director, anio, duracion, genero)
    VALUES (p_titulo, p_director, p_anio, p_duracion, p_genero);
END //
DELIMITER ;

-- Procedimiento para listar películas
DELIMITER //
CREATE PROCEDURE sp_listar_pelicula()
BEGIN
    SELECT id, titulo, director, anio, duracion, genero
    FROM Cartelera
    ORDER BY id DESC;
END //
DELIMITER ;
