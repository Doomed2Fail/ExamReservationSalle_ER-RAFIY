# Réservation de salles

Application Java Swing de gestion de réservations de salles, avec JDBC, sockets TCP, threads et sérialisation.

## Installation

1. Installer et démarrer MySQL Server, puis importer `ReservationDB.sql`.
2. Configurer si nécessaire `DB_URL`, `DB_USER` et `DB_PASSWORD` dans l'environnement du serveur. Par défaut : `jdbc:mysql://localhost:3306/ReservationDB` et utilisateur `root`.
3. Télécharger la version pour son système depuis les [Releases](../../releases), puis démarrer le serveur et le client.

Sur Windows : lancer `ReservationServeur/ReservationServeur.exe`, puis `ReservationClient/ReservationClient.exe`. Sur macOS : lancer `Demarrer-serveur.command`, puis `ReservationClient.app`. Le serveur et MySQL doivent rester démarrés.

## Comptes de test

| Nom | E-mail | Mot de passe | Rôle |
|---|---|---|---|
| Taha | `taha@example.com` | `1234` | Administrateur |
| Amine | `amine@example.com` | `1234` | Utilisateur |
| Sara | `sara@example.com` | `1234` | Utilisateur |

## Code source

Avec un JDK 17 ou supérieur, ajouter [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) au classpath, puis lancer `ReservationServer` et `ApplicationReservation`. Les tests sont dans le dossier `tests`.

Les comptes sont destinés à la démonstration ; les mots de passe et la communication réseau ne sont pas chiffrés. Le contrôle des conflits utilise des transactions et un verrouillage en base pour les opérations de l'application.

**Auteur :** Taha Amine ER-RAFIY · **Licence :** MIT. MySQL Connector/J dispose de sa propre licence.
