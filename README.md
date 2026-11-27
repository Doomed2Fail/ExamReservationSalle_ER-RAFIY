# Réservation de salles

Application Java Swing de gestion des réservations de salles, réalisée avec JDBC, sockets TCP, threads, sérialisation et gestion de fichiers.

## Préparer la base

Installer et démarrer MySQL Server, puis importer `ReservationDB.sql` dans MySQL. Le serveur de l'application attend par défaut la base `ReservationDB` sur `localhost:3306`.

Le script crée trois comptes de démonstration : `taha@example.com` / `1234` (administrateur), `amine@example.com` / `1234` et `sara@example.com` / `1234` (utilisateurs). Ces identifiants servent uniquement aux tests.

Configurer les variables d'environnement avant de lancer le serveur :

- `DB_URL` : adresse JDBC, par défaut `jdbc:mysql://localhost:3306/ReservationDB`.
- `DB_USER` : nom d'utilisateur MySQL, par défaut `root`.
- `DB_PASSWORD` : mot de passe MySQL. Ne pas publier de mot de passe réel.

## Démarrer les applications

Dans la page Releases, télécharger l'archive correspondant à son système et l'extraire. Démarrer d'abord **ReservationServeur**, puis **ReservationClient**. Le serveur doit rester en cours d'exécution. Les deux applications doivent pouvoir communiquer sur le port TCP 5000 ; le client se connecte à `localhost`.

Sur Windows, démarrer `ReservationServeur\ReservationServeur.exe`, puis `ReservationClient\ReservationClient.exe`. Sur macOS, lancer `Demarrer-serveur.command`, laisser le Terminal ouvert, puis ouvrir `ReservationClient.app`. Les programmes contiennent leur environnement Java. Une base MySQL fonctionnelle reste nécessaire séparément.

## Exécuter le code source

Avec un JDK 17 ou supérieur, ajouter le pilote officiel [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) au classpath, compiler les fichiers `src/*.java`, puis lancer `ReservationServer` et `ApplicationReservation` dans cet ordre. Dans IntelliJ, ajouter le JAR du connecteur comme bibliothèque du projet et configurer les variables d'environnement du serveur.

## Tests

Les classes du dossier `tests` vérifient les fichiers, la déconnexion, l'authentification et les réservations simultanées. `TestProjet` crée puis supprime ses données temporaires : il requiert la base et un serveur démarré avec les comptes de démonstration.

## Informations

Les opérations concurrentes passent par des transactions et un verrouillage des salles en base. Les écritures directes en SQL qui ne suivent pas ce protocole peuvent le contourner. La sauvegarde binaire peut être relue dans l'application sans importer les données dans la base.

Projet pédagogique : les mots de passe de démonstration sont stockés en clair et la communication client-serveur n'est pas chiffrée. Ne pas utiliser ce projet avec des données sensibles ou l'exposer sur Internet.

Auteur : Taha Amine ER-RAFIY. Licence MIT pour le code du projet. MySQL Connector/J est fourni dans les versions téléchargeables sous sa propre licence.
