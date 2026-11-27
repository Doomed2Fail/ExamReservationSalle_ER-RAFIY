CREATE DATABASE IF NOT EXISTS ReservationDB;
USE ReservationDB;
CREATE TABLE IF NOT EXISTS Utilisateur (id INT PRIMARY KEY AUTO_INCREMENT, nom VARCHAR(100) NOT NULL, email VARCHAR(150) NOT NULL UNIQUE, motDePasse VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS Salle (id INT PRIMARY KEY AUTO_INCREMENT, nom VARCHAR(100) NOT NULL, type VARCHAR(50) NOT NULL, capacite INT NOT NULL, disponible BOOLEAN NOT NULL DEFAULT TRUE) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS Reservation (id INT PRIMARY KEY AUTO_INCREMENT, idUtilisateur INT NOT NULL, idSalle INT NOT NULL, date DATE NOT NULL, heureDebut TIME NOT NULL, heureFin TIME NOT NULL, motif VARCHAR(255), statut VARCHAR(30) NOT NULL, FOREIGN KEY (idUtilisateur) REFERENCES Utilisateur(id), FOREIGN KEY (idSalle) REFERENCES Salle(id)) ENGINE=InnoDB;
INSERT IGNORE INTO Utilisateur (nom,email,motDePasse,role) VALUES ('Taha','taha@example.com','1234','ADMIN'),('Amine','amine@example.com','1234','UTILISATEUR'),('Sara','sara@example.com','1234','UTILISATEUR');
INSERT INTO Salle (nom,type,capacite,disponible) SELECT 'Salle A','Cours',30,TRUE WHERE NOT EXISTS (SELECT 1 FROM Salle WHERE nom='Salle A');
INSERT INTO Salle (nom,type,capacite,disponible) SELECT 'Salle B','Reunion',15,TRUE WHERE NOT EXISTS (SELECT 1 FROM Salle WHERE nom='Salle B');
INSERT INTO Salle (nom,type,capacite,disponible) SELECT 'Salle C','Conference',100,TRUE WHERE NOT EXISTS (SELECT 1 FROM Salle WHERE nom='Salle C');
