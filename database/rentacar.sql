-- Esquema y procedimientos almacenados para el proyecto RentaCar.
-- Compatible con MySQL 8.0+ / MySQL Connector/J.
-- Ejecutar este archivo una vez (o volverlo a ejecutar para recrear los SP).

CREATE DATABASE IF NOT EXISTS rentacar
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
USE rentacar;

CREATE TABLE IF NOT EXISTS cliente (
    cedula INT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    fechaN DATE NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    email VARCHAR(160) NOT NULL,
    PRIMARY KEY (cedula)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS empleado (
    cedula INT NOT NULL,
    nombre VARCHAR(120) NOT NULL,
    fechaIng DATE NOT NULL,
    direccion VARCHAR(255) NOT NULL,
    telefono VARCHAR(30) NOT NULL,
    email VARCHAR(160) NOT NULL,
    nickname VARCHAR(60) NOT NULL,
    pass VARCHAR(255) NOT NULL,
    PRIMARY KEY (cedula),
    UNIQUE KEY uq_empleado_nickname (nickname)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vehiculo (
    placa VARCHAR(20) NOT NULL,
    marca VARCHAR(60) NOT NULL,
    vin VARCHAR(40) NOT NULL,
    modelo VARCHAR(80) NOT NULL,
    tipo VARCHAR(50) NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (placa),
    UNIQUE KEY uq_vehiculo_vin (vin),
    CONSTRAINT chk_vehiculo_precio CHECK (precio >= 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS temporada (
    idTemporada INT NOT NULL AUTO_INCREMENT,
    nombre VARCHAR(100) NOT NULL,
    porDec TINYINT UNSIGNED NOT NULL DEFAULT 0,
    PRIMARY KEY (idTemporada),
    UNIQUE KEY uq_temporada_nombre (nombre),
    CONSTRAINT chk_temporada_porcentaje CHECK (porDec <= 100)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS reserva (
    numReserva INT NOT NULL AUTO_INCREMENT,
    fecha DATETIME NOT NULL,
    empleado INT NOT NULL,
    cliente INT NOT NULL,
    temporada INT NOT NULL,
    descuento DECIMAL(12,2) NOT NULL DEFAULT 0,
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0,
    total DECIMAL(12,2) NOT NULL DEFAULT 0,
    PRIMARY KEY (numReserva),
    KEY ix_reserva_empleado (empleado),
    KEY ix_reserva_cliente (cliente),
    KEY ix_reserva_temporada (temporada),
    CONSTRAINT fk_reserva_empleado FOREIGN KEY (empleado) REFERENCES empleado (cedula)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_cliente FOREIGN KEY (cliente) REFERENCES cliente (cedula)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_reserva_temporada FOREIGN KEY (temporada) REFERENCES temporada (idTemporada)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS detalleReserva (
    IdDetalle INT NOT NULL AUTO_INCREMENT,
    numReserva INT NOT NULL,
    vehiculo VARCHAR(20) NOT NULL,
    fechaInicio DATETIME NOT NULL,
    cantDias INT NOT NULL,
    precio DECIMAL(12,2) NOT NULL,
    subTotal DECIMAL(12,2) NOT NULL,
    PRIMARY KEY (IdDetalle),
    UNIQUE KEY uq_detalle_reserva_vehiculo (numReserva, vehiculo),
    KEY ix_detalle_vehiculo_fechas (vehiculo, fechaInicio),
    CONSTRAINT chk_detalle_dias CHECK (cantDias > 0),
    CONSTRAINT chk_detalle_precio CHECK (precio >= 0),
    CONSTRAINT fk_detalle_reserva FOREIGN KEY (numReserva) REFERENCES reserva (numReserva)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_detalle_vehiculo FOREIGN KEY (vehiculo) REFERENCES vehiculo (placa)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;

DROP PROCEDURE IF EXISTS insertarCliente;
DROP PROCEDURE IF EXISTS modificarCliente;
DROP PROCEDURE IF EXISTS eliminarCliente;
DROP PROCEDURE IF EXISTS mostrarClientes;
DROP PROCEDURE IF EXISTS filtrarClientes;
DROP PROCEDURE IF EXISTS insertarEmpleado;
DROP PROCEDURE IF EXISTS modificarEmpleado;
DROP PROCEDURE IF EXISTS eliminarEmpleado;
DROP PROCEDURE IF EXISTS mostrarEmpleados;
DROP PROCEDURE IF EXISTS filtrarEmpleados;
DROP PROCEDURE IF EXISTS insertarVehiculo;
DROP PROCEDURE IF EXISTS modificarVehiculo;
DROP PROCEDURE IF EXISTS eliminarVehiculo;
DROP PROCEDURE IF EXISTS mostrarVehiculos;
DROP PROCEDURE IF EXISTS filtrarVehiculos;
DROP PROCEDURE IF EXISTS modificarVehiculoConRecalculo;
DROP PROCEDURE IF EXISTS insertarTemporada;
DROP PROCEDURE IF EXISTS modificarTemporada;
DROP PROCEDURE IF EXISTS eliminarTemporada;
DROP PROCEDURE IF EXISTS mostrarTemporadas;
DROP PROCEDURE IF EXISTS filtrarTemporadas;
DROP PROCEDURE IF EXISTS siguienteIdTemporada;
DROP PROCEDURE IF EXISTS listarTemporadas;
DROP PROCEDURE IF EXISTS modificarTemporadaConRecalculo;
DROP PROCEDURE IF EXISTS insertarReserva;
DROP PROCEDURE IF EXISTS modificarReserva;
DROP PROCEDURE IF EXISTS insertarDetalleReserva;
DROP PROCEDURE IF EXISTS eliminarDetallesPorReserva;
DROP PROCEDURE IF EXISTS mostrarReservas;
DROP PROCEDURE IF EXISTS filtrarReservas;
DROP PROCEDURE IF EXISTS siguienteIdReserva;
DROP PROCEDURE IF EXISTS obtenerReservaPorNumero;
DROP PROCEDURE IF EXISTS obtenerDetallesPorReserva;
DROP PROCEDURE IF EXISTS eliminarReserva;
DROP PROCEDURE IF EXISTS verificarDisponibleVehiculo;

DELIMITER $$

CREATE PROCEDURE insertarCliente(IN p_cedula INT, IN p_nombre VARCHAR(120), IN p_fechaN DATE,
    IN p_direccion VARCHAR(255), IN p_telefono VARCHAR(30), IN p_email VARCHAR(160))
BEGIN
    INSERT INTO cliente VALUES (p_cedula, p_nombre, p_fechaN, p_direccion, p_telefono, p_email);
END$$

CREATE PROCEDURE modificarCliente(IN p_cedula INT, IN p_nombre VARCHAR(120), IN p_fechaN DATE,
    IN p_direccion VARCHAR(255), IN p_telefono VARCHAR(30), IN p_email VARCHAR(160))
BEGIN
    UPDATE cliente SET nombre=p_nombre, fechaN=p_fechaN, direccion=p_direccion,
        telefono=p_telefono, email=p_email WHERE cedula=p_cedula;
END$$

CREATE PROCEDURE eliminarCliente(IN p_cedula INT)
BEGIN
    DELETE FROM cliente WHERE cedula=p_cedula;
END$$

CREATE PROCEDURE mostrarClientes()
BEGIN
    SELECT cedula, nombre, fechaN, direccion, telefono, email FROM cliente ORDER BY cedula;
END$$

CREATE PROCEDURE filtrarClientes(IN p_buscar VARCHAR(255))
BEGIN
    SELECT cedula, nombre, fechaN, direccion, telefono, email FROM cliente
    WHERE CAST(cedula AS CHAR) LIKE CONCAT('%',p_buscar,'%') OR nombre LIKE CONCAT('%',p_buscar,'%')
       OR direccion LIKE CONCAT('%',p_buscar,'%') OR telefono LIKE CONCAT('%',p_buscar,'%')
       OR email LIKE CONCAT('%',p_buscar,'%') ORDER BY cedula;
END$$

CREATE PROCEDURE insertarEmpleado(IN p_cedula INT, IN p_nombre VARCHAR(120), IN p_fecha DATE,
    IN p_direccion VARCHAR(255), IN p_telefono VARCHAR(30), IN p_email VARCHAR(160),
    IN p_nickname VARCHAR(60), IN p_pass VARCHAR(255))
BEGIN
    INSERT INTO empleado VALUES (p_cedula,p_nombre,p_fecha,p_direccion,p_telefono,p_email,p_nickname,p_pass);
END$$

CREATE PROCEDURE modificarEmpleado(IN p_cedula INT, IN p_nombre VARCHAR(120), IN p_fecha DATE,
    IN p_direccion VARCHAR(255), IN p_telefono VARCHAR(30), IN p_email VARCHAR(160),
    IN p_nickname VARCHAR(60), IN p_pass VARCHAR(255))
BEGIN
    UPDATE empleado SET nombre=p_nombre, fechaIng=p_fecha, direccion=p_direccion, telefono=p_telefono,
        email=p_email, nickname=p_nickname, pass=p_pass WHERE cedula=p_cedula;
END$$

CREATE PROCEDURE eliminarEmpleado(IN p_cedula INT)
BEGIN
    DELETE FROM empleado WHERE cedula=p_cedula;
END$$

CREATE PROCEDURE mostrarEmpleados()
BEGIN
    SELECT cedula, nombre, fechaIng, direccion, telefono, email, nickname, pass
    FROM empleado ORDER BY cedula;
END$$

CREATE PROCEDURE filtrarEmpleados(IN p_buscar VARCHAR(255))
BEGIN
    SELECT cedula, nombre, fechaIng, direccion, telefono, email, nickname, pass FROM empleado
    WHERE CAST(cedula AS CHAR) LIKE CONCAT('%',p_buscar,'%') OR nombre LIKE CONCAT('%',p_buscar,'%')
       OR direccion LIKE CONCAT('%',p_buscar,'%') OR telefono LIKE CONCAT('%',p_buscar,'%')
       OR email LIKE CONCAT('%',p_buscar,'%') OR nickname LIKE CONCAT('%',p_buscar,'%') ORDER BY cedula;
END$$

CREATE PROCEDURE insertarVehiculo(IN p_placa VARCHAR(20), IN p_marca VARCHAR(60), IN p_vin VARCHAR(40),
    IN p_modelo VARCHAR(80), IN p_tipo VARCHAR(50), IN p_precio DECIMAL(12,2))
BEGIN
    INSERT INTO vehiculo VALUES (p_placa,p_marca,p_vin,p_modelo,p_tipo,p_precio);
END$$

CREATE PROCEDURE modificarVehiculo(IN p_placa VARCHAR(20), IN p_marca VARCHAR(60), IN p_vin VARCHAR(40),
    IN p_modelo VARCHAR(80), IN p_tipo VARCHAR(50), IN p_precio DECIMAL(12,2))
BEGIN
    UPDATE vehiculo SET marca=p_marca, vin=p_vin, modelo=p_modelo, tipo=p_tipo, precio=p_precio
    WHERE placa=p_placa;
END$$

CREATE PROCEDURE eliminarVehiculo(IN p_placa VARCHAR(20))
BEGIN
    DELETE FROM vehiculo WHERE placa=p_placa;
END$$

CREATE PROCEDURE mostrarVehiculos()
BEGIN
    SELECT placa, marca, vin, modelo, tipo, precio FROM vehiculo ORDER BY placa;
END$$

CREATE PROCEDURE filtrarVehiculos(IN p_buscar VARCHAR(255))
BEGIN
    SELECT placa, marca, vin, modelo, tipo, precio FROM vehiculo
    WHERE placa LIKE CONCAT('%',p_buscar,'%') OR marca LIKE CONCAT('%',p_buscar,'%')
       OR vin LIKE CONCAT('%',p_buscar,'%') OR modelo LIKE CONCAT('%',p_buscar,'%')
       OR tipo LIKE CONCAT('%',p_buscar,'%') OR CAST(precio AS CHAR) LIKE CONCAT('%',p_buscar,'%')
    ORDER BY placa;
END$$

CREATE PROCEDURE modificarVehiculoConRecalculo(IN p_placa VARCHAR(20), IN p_marca VARCHAR(60),
    IN p_vin VARCHAR(40), IN p_modelo VARCHAR(80), IN p_tipo VARCHAR(50), IN p_precio DECIMAL(12,2),
    OUT p_resultado INT)
BEGIN
    DECLARE v_reservas INT DEFAULT 0;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; SET p_resultado=3; END;
    START TRANSACTION;
    SELECT COUNT(DISTINCT numReserva) INTO v_reservas FROM detalleReserva WHERE vehiculo=p_placa;
    UPDATE vehiculo SET marca=p_marca, vin=p_vin, modelo=p_modelo, tipo=p_tipo, precio=p_precio
      WHERE placa=p_placa;
    UPDATE detalleReserva SET precio=p_precio, subTotal=p_precio*cantDias WHERE vehiculo=p_placa;
    UPDATE reserva r JOIN (SELECT d.numReserva, SUM(d.subTotal) suma
        FROM detalleReserva d WHERE d.vehiculo=p_placa GROUP BY d.numReserva) x ON x.numReserva=r.numReserva
      JOIN temporada t ON t.idTemporada=r.temporada
      SET r.subtotal=x.suma, r.descuento=x.suma*t.porDec/100, r.total=x.suma-(x.suma*t.porDec/100);
    COMMIT;
    SET p_resultado=IF(v_reservas=0,1,2);
END$$

CREATE PROCEDURE insertarTemporada(IN p_nombre VARCHAR(100), IN p_porDec TINYINT UNSIGNED)
BEGIN
    INSERT INTO temporada (nombre,porDec) VALUES (p_nombre,p_porDec);
END$$

CREATE PROCEDURE modificarTemporada(IN p_id INT, IN p_nombre VARCHAR(100), IN p_porDec TINYINT UNSIGNED)
BEGIN
    UPDATE temporada SET nombre=p_nombre, porDec=p_porDec WHERE idTemporada=p_id;
END$$

CREATE PROCEDURE eliminarTemporada(IN p_id INT)
BEGIN
    DELETE FROM temporada WHERE idTemporada=p_id;
END$$

CREATE PROCEDURE mostrarTemporadas()
BEGIN
    SELECT idTemporada, nombre, porDec FROM temporada ORDER BY idTemporada;
END$$

CREATE PROCEDURE filtrarTemporadas(IN p_buscar VARCHAR(255))
BEGIN
    SELECT idTemporada, nombre, porDec FROM temporada
    WHERE CAST(idTemporada AS CHAR) LIKE CONCAT('%',p_buscar,'%')
       OR nombre LIKE CONCAT('%',p_buscar,'%') OR CAST(porDec AS CHAR) LIKE CONCAT('%',p_buscar,'%')
    ORDER BY idTemporada;
END$$

CREATE PROCEDURE siguienteIdTemporada()
BEGIN
    SELECT COALESCE(MAX(idTemporada),0)+1 AS siguienteId FROM temporada;
END$$

CREATE PROCEDURE listarTemporadas()
BEGIN
    SELECT idTemporada, nombre, porDec FROM temporada ORDER BY nombre;
END$$

CREATE PROCEDURE modificarTemporadaConRecalculo(IN p_id INT, IN p_nombre VARCHAR(100), IN p_porDec TINYINT UNSIGNED)
BEGIN
    DECLARE v_reservas INT DEFAULT 0;
    DECLARE v_resultado INT DEFAULT 3;
    DECLARE EXIT HANDLER FOR SQLEXCEPTION BEGIN ROLLBACK; SELECT 3 AS resultado; END;
    START TRANSACTION;
    SELECT COUNT(*) INTO v_reservas FROM reserva WHERE temporada=p_id;
    UPDATE temporada SET nombre=p_nombre, porDec=p_porDec WHERE idTemporada=p_id;
    UPDATE reserva r JOIN temporada t ON t.idTemporada=r.temporada
      JOIN (SELECT numReserva, SUM(subTotal) suma FROM detalleReserva GROUP BY numReserva) d
        ON d.numReserva=r.numReserva
      SET r.subtotal=d.suma, r.descuento=d.suma*t.porDec/100, r.total=d.suma-(d.suma*t.porDec/100)
      WHERE r.temporada=p_id;
    COMMIT;
    SET v_resultado=IF(v_reservas=0,1,2);
    SELECT v_resultado AS resultado;
END$$

CREATE PROCEDURE insertarReserva(IN p_fecha DATETIME, IN p_empleado INT, IN p_cliente INT,
    IN p_temporada INT, IN p_descuento DECIMAL(12,2), IN p_subtotal DECIMAL(12,2), IN p_total DECIMAL(12,2))
BEGIN
    INSERT INTO reserva (fecha,empleado,cliente,temporada,descuento,subtotal,total)
    VALUES (p_fecha,p_empleado,p_cliente,p_temporada,p_descuento,p_subtotal,p_total);
    SELECT LAST_INSERT_ID() AS numReserva;
END$$

CREATE PROCEDURE modificarReserva(IN p_numReserva INT, IN p_fecha DATETIME, IN p_empleado INT,
    IN p_cliente INT, IN p_temporada INT, IN p_descuento DECIMAL(12,2),
    IN p_subtotal DECIMAL(12,2), IN p_total DECIMAL(12,2))
BEGIN
    UPDATE reserva SET fecha=p_fecha, empleado=p_empleado, cliente=p_cliente, temporada=p_temporada,
        descuento=p_descuento, subtotal=p_subtotal, total=p_total WHERE numReserva=p_numReserva;
END$$

CREATE PROCEDURE insertarDetalleReserva(IN p_numReserva INT, IN p_vehiculo VARCHAR(20), IN p_fechaInicio DATETIME,
    IN p_cantDias INT, IN p_precio DECIMAL(12,2), IN p_subTotal DECIMAL(12,2))
BEGIN
    INSERT INTO detalleReserva (numReserva,vehiculo,fechaInicio,cantDias,precio,subTotal)
    VALUES (p_numReserva,p_vehiculo,p_fechaInicio,p_cantDias,p_precio,p_subTotal);
END$$

CREATE PROCEDURE eliminarDetallesPorReserva(IN p_numReserva INT)
BEGIN
    DELETE FROM detalleReserva WHERE numReserva=p_numReserva;
END$$

CREATE PROCEDURE mostrarReservas()
BEGIN
    SELECT r.numReserva, r.fecha, e.nombre AS empleado, c.nombre AS cliente, t.nombre AS temporada,
        r.descuento, r.subtotal, r.total FROM reserva r
      JOIN empleado e ON e.cedula=r.empleado JOIN cliente c ON c.cedula=r.cliente
      JOIN temporada t ON t.idTemporada=r.temporada ORDER BY r.numReserva;
END$$

CREATE PROCEDURE filtrarReservas(IN p_buscar VARCHAR(255))
BEGIN
    SELECT r.numReserva, r.fecha, e.nombre AS empleado, c.nombre AS cliente, t.nombre AS temporada,
        r.descuento, r.subtotal, r.total FROM reserva r
      JOIN empleado e ON e.cedula=r.empleado JOIN cliente c ON c.cedula=r.cliente
      JOIN temporada t ON t.idTemporada=r.temporada
    WHERE CAST(r.numReserva AS CHAR) LIKE CONCAT('%',p_buscar,'%')
       OR e.nombre LIKE CONCAT('%',p_buscar,'%') OR c.nombre LIKE CONCAT('%',p_buscar,'%')
       OR t.nombre LIKE CONCAT('%',p_buscar,'%') ORDER BY r.numReserva;
END$$

CREATE PROCEDURE siguienteIdReserva()
BEGIN
    SELECT COALESCE(MAX(numReserva),0)+1 AS siguienteId FROM reserva;
END$$

CREATE PROCEDURE obtenerReservaPorNumero(IN p_numReserva INT)
BEGIN
    SELECT numReserva, fecha, empleado, cliente, temporada, descuento, subtotal, total
    FROM reserva WHERE numReserva=p_numReserva;
END$$

CREATE PROCEDURE obtenerDetallesPorReserva(IN p_numReserva INT)
BEGIN
    SELECT IdDetalle, numReserva, vehiculo, fechaInicio, cantDias, precio, subTotal
    FROM detalleReserva WHERE numReserva=p_numReserva ORDER BY IdDetalle;
END$$

CREATE PROCEDURE eliminarReserva(IN p_numReserva INT)
BEGIN
    DELETE FROM reserva WHERE numReserva=p_numReserva;
END$$

CREATE PROCEDURE verificarDisponibleVehiculo(IN p_placa VARCHAR(20), IN p_fechaInicio DATETIME,
    IN p_cantDias INT, IN p_numReservaActual INT)
BEGIN
    SELECT d.IdDetalle FROM detalleReserva d
    WHERE d.vehiculo=p_placa AND d.numReserva<>p_numReservaActual
      AND p_fechaInicio < DATE_ADD(d.fechaInicio, INTERVAL d.cantDias DAY)
      AND DATE_ADD(p_fechaInicio, INTERVAL p_cantDias DAY) > d.fechaInicio
    LIMIT 1;
END$$

DELIMITER ;

-- Temporada requerida por la FK de reserva. Es útil al iniciar la aplicación
-- antes de que el usuario cree sus temporadas propias.
INSERT IGNORE INTO temporada (idTemporada,nombre,porDec) VALUES (1,'General',0);
