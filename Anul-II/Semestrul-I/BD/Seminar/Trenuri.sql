CREATE DATABASE MersulTrenurilor;
GO

USE MersulTrenurilor;
GO

CREATE TABLE TipuriTren(
    id_tip INT PRIMARY KEY IDENTITY (1,1),
    descriere VARCHAR(100)
)

CREATE TABLE Trenuri(
    id_tr INT PRIMARY KEY IDENTITY (1,1),
    nume VARCHAR(30),
    id_tip INT FOREIGN KEY REFERENCES TipuriTren(id_tip)
)

CREATE TABLE Statii(
    id_s INT PRIMARY KEY IDENTITY(1,1),
    nume VARCHAR(30)
)

CREATE TABLE Rute(
    id_r INT PRIMARY KEY IDENTITY (1,1),
    nume VARCHAR(30),
    id_tr INT FOREIGN KEY REFERENCES Trenuri(id_tr)
)

CREATE TABLE RuteStatii(
    id_s INT FOREIGN KEY REFERENCES Statii(id_s),
    id_r INT FOREIGN KEY REFERENCES Rute(id_r),
    CONSTRAINT pk_RuteStatii PRIMARY KEY (id_s, id_r),

)3