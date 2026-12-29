CREATE DATABASE if not exists agenciavuelos;
--
USE agenciavuelos;
--
CREATE TABLE IF NOT EXISTS ciudades (
                                        idciudad int auto_increment primary key,
                                        nombre varchar(50) not null,
                                        pais varchar(50) not null,
                                        poblacion int,
                                        codigoaeropuerto char(3) not null UNIQUE,
                                        zonahoraria varchar(10));
--
CREATE TABLE IF NOT EXISTS aerolineas (
                                          idaerolinea int auto_increment primary key,
                                          nombre varchar(50) not null,
                                          codigoiata char(2) not null UNIQUE,
                                          pais varchar(50) not null,
                                          fechafundacion date,
                                          valoracion decimal(3,1));
--
CREATE TABLE IF NOT EXISTS vuelos (
                                      idvuelo int auto_increment primary key,
                                      codigovuelo varchar(10) not null UNIQUE,
                                      idaerolinea int not null,
                                      idorigen int not null,
                                      iddestino int not null,
                                      fechasalida date not null,
                                      duracionminutos int not null,
                                      precio decimal(8,2) not null,
                                      plazasdisponibles int not null,
                                      foreign key (idaerolinea) references aerolineas(idaerolinea) on delete cascade,
                                      foreign key (idorigen) references ciudades(idciudad) on delete cascade,
                                      foreign key (iddestino) references ciudades(idciudad) on delete cascade);
--
CREATE TABLE IF NOT EXISTS pasajeros (
                                         idpasajero int auto_increment primary key,
                                         nombre varchar(50) not null,
                                         apellidos varchar(100) not null,
                                         email varchar(100) not null UNIQUE,
                                         telefono varchar(15),
                                         fechanacimiento date not null,
                                         nacionalidad varchar(50));
--
CREATE TABLE IF NOT EXISTS reservas (
                                        idreserva int auto_increment primary key,
                                        idpasajero int not null,
                                        idvuelo int not null,
                                        fechareserva date not null,
                                        asientos int not null default 1,
                                        cabina varchar(20) not null,
                                        tarifa varchar(20) not null,
                                        preciototal decimal(10,2) not null,
                                        metodopago varchar(30) not null,
                                        foreign key (idpasajero) references pasajeros(idpasajero) on delete cascade,
                                        foreign key (idvuelo) references vuelos(idvuelo) on delete cascade);
--
create function existeCodigoAeropuerto(f_codigo char(3))
    returns bit
    reads sql data
begin
    declare i int;
    select count(*) into i from ciudades where codigoaeropuerto = f_codigo;
    return i > 0;
end;
--
create function existeCodigoIata(f_codigo char(2))
    returns bit
    reads sql data
begin
    declare i int;
    select count(*) into i from aerolineas where codigoiata = f_codigo;
    return i > 0;
end;
--
create function existeCodigoVuelo(f_codigo varchar(10))
    returns bit
    reads sql data
begin
    declare i int;
    select count(*) into i from vuelos where codigovuelo = f_codigo;
    return i > 0;
end;
--
create function existeEmailPasajero(f_email varchar(100))
    returns bit
    reads sql data
begin
    declare i int;
    select count(*) into i from pasajeros where email = f_email;
    return i > 0;
end;
--
INSERT INTO ciudades (nombre, pais, poblacion, codigoaeropuerto, zonahoraria) VALUES
('Zaragoza', 'Espana', 675000, 'ZAZ', 'UTC+1'),
('Madrid', 'Espana', 3400000, 'MAD', 'UTC+1'),
('Paris', 'Francia', 2100000, 'CDG', 'UTC+1'),
('Londres', 'Reino Unido', 8900000, 'LHR', 'UTC+0'),
('Roma', 'Italia', 2800000, 'FCO', 'UTC+1');
--
INSERT INTO aerolineas (nombre, codigoiata, pais, fechafundacion, valoracion) VALUES
('Iberia', 'IB', 'Espana', '1927-06-28', 7.8),
('Vueling', 'VY', 'Espana', '2004-02-01', 6.9),
('Ryanair', 'FR', 'Irlanda', '1984-11-28', 6.2),
('Air France', 'AF', 'Francia', '1933-10-07', 7.5);
--
INSERT INTO vuelos (codigovuelo, idaerolinea, idorigen, iddestino, fechasalida, duracionminutos, precio, plazasdisponibles) VALUES
('FR4021', 3, 1, 4, '2027-02-10', 140, 59.99, 120),
('IB3170', 1, 2, 3, '2027-02-14', 125, 149.00, 80),
('IB3230', 1, 2, 5, '2027-03-01', 150, 189.50, 150),
('AF1149', 4, 3, 2, '2027-02-20', 120, 135.75, 60);
--
INSERT INTO pasajeros (nombre, apellidos, email, telefono, fechanacimiento, nacionalidad) VALUES
('Laura', 'Gomez Perez', 'laura@mail.com', '600111222', '1998-04-12', 'Espanola'),
('Marc', 'Dubois', 'marc@mail.fr', '612345678', '1990-09-30', 'Francesa'),
('Javier', 'Lopez Martin', 'javi@mail.com', '655987321', '2003-01-05', 'Espanola');
--
INSERT INTO reservas (idpasajero, idvuelo, fechareserva, asientos, cabina, tarifa, preciototal, metodopago) VALUES
(1, 1, '2026-12-01', 2, 'Turista', 'Básica', 119.98, 'Tarjeta'),
(2, 4, '2026-12-05', 1, 'Business', 'Flexible', 271.50, 'PayPal'),
(3, 3, '2026-12-10', 1, 'Turista', 'Óptima', 189.50, 'Transferencia');
