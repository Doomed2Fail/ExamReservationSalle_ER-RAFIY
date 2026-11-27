import java.sql.*;

public class TestAdministration {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        String nom = "TEST_SALLE_" + System.currentTimeMillis();
        String id = null;
        try (ReservationClient admin = new ReservationClient("localhost", port);
             ReservationClient utilisateur = new ReservationClient("localhost", port)) {
            if (!admin.envoyer(new Request("AUTH", "taha@example.com", "1234")).succes) throw new Exception("Connexion admin échouée");
            if (!utilisateur.envoyer(new Request("AUTH", "amine@example.com", "1234")).succes) throw new Exception("Connexion utilisateur échouée");
            if (utilisateur.envoyer(new Request("SALLE_AJOUT", nom, "Test", "12", "true")).succes) throw new Exception("Droits administrateur non vérifiés");
            if (!admin.envoyer(new Request("SALLE_AJOUT", nom, "Test", "12", "true")).succes) throw new Exception("Ajout salle échoué");
            Response salles = admin.envoyer(new Request("SALLES"));
            for (String[] ligne : salles.lignes) if (ligne[1].equals(nom)) id = ligne[0];
            if (id == null) throw new Exception("Salle ajoutée introuvable");
            if (!admin.envoyer(new Request("SALLE_MODIFIER", id, nom, "Test modifié", "20", "true")).succes) throw new Exception("Modification salle échouée");
            if (!admin.envoyer(new Request("SALLE_SUPPRIMER", id)).succes) throw new Exception("Suppression salle échouée");
            System.out.println("Administration des salles et vérification des droits : OK");
        } finally {
            try (Connection connexion = DatabaseConnection.getConnection(); PreparedStatement requete = connexion.prepareStatement("DELETE FROM Salle WHERE nom=?")) {
                requete.setString(1, nom);
                requete.executeUpdate();
            }
        }
    }
}
