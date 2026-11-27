import java.sql.*;

public class ReservationDAO {
    public static Response authentifier(Request r) {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT id, role FROM Utilisateur WHERE email=? AND motDePasse=?")) {
            p.setString(1, r.valeurs.get(0));
            p.setString(2, r.valeurs.get(1));
            try (ResultSet rs = p.executeQuery()) {
                if (rs.next()) {
                    Response resultat = new Response(true, "Connexion réussie");
                    resultat.lignes.add(new String[]{rs.getString(1), rs.getString(2)});
                    return resultat;
                }
            }
            return new Response(false, "Email ou mot de passe incorrect");
        } catch (SQLException e) {
            return new Response(false, "Erreur de base de données : " + e.getMessage());
        }
    }

    public static Response executer(Request r, int utilisateur, String role) {
        try (Connection c = DatabaseConnection.getConnection()) {
            switch (r.operation) {
                case "SALLES": return lire(c, "SELECT id, nom, type, capacite, disponible FROM Salle ORDER BY id", 5);
                case "RESERVATIONS": return lire(c, "SELECT id, idUtilisateur, idSalle, date, heureDebut, heureFin, motif, statut FROM Reservation ORDER BY date, heureDebut", 8);
                case "AJOUT": return reserver(c, r, utilisateur);
                case "MODIFIER": return modifier(c, r, utilisateur, role);
                case "SALLE_AJOUT":
                case "SALLE_MODIFIER":
                case "SALLE_SUPPRIMER": return gererSalle(c, r, role);
                case "ANNULER":
                    try (PreparedStatement p = c.prepareStatement("UPDATE Reservation SET statut='ANNULEE' WHERE id=? AND (idUtilisateur=? OR ?='ADMIN')")) {
                        p.setInt(1, Integer.parseInt(r.valeurs.get(0))); p.setInt(2, utilisateur); p.setString(3, role);
                        int n=p.executeUpdate(); return new Response(n>0,n>0?"Réservation annulée":"Réservation introuvable");
                    }
                case "SUPPRIMER":
                    try (PreparedStatement p = c.prepareStatement("DELETE FROM Reservation WHERE id=? AND (idUtilisateur=? OR ?='ADMIN')")) {
                        p.setInt(1, Integer.parseInt(r.valeurs.get(0)));
                        p.setInt(2, utilisateur);
                        p.setString(3, role);
                        return new Response(p.executeUpdate() > 0, "Suppression effectuée ou réservation introuvable");
                    }
                default: return new Response(false, "Opération inconnue");
            }
        } catch (Exception e) {
            return new Response(false, "Erreur : " + e.getMessage());
        }
    }

    private static Response lire(Connection c, String sql, int colonnes) throws SQLException {
        Response r = new Response(true, "Lecture réussie");
        try (PreparedStatement p = c.prepareStatement(sql); ResultSet rs = p.executeQuery()) {
            while (rs.next()) {
                String[] ligne = new String[colonnes];
                for (int i = 0; i < colonnes; i++) ligne[i] = rs.getString(i + 1);
                r.lignes.add(ligne);
            }
        }
        return r;
    }

    private static Response reserver(Connection c, Request r, int utilisateur) throws SQLException {
        int salle = Integer.parseInt(r.valeurs.get(0));
        String date = r.valeurs.get(1);
        String debut = r.valeurs.get(2);
        String fin = r.valeurs.get(3);
        String motif = r.valeurs.get(4);
        if (!Time.valueOf(debut).before(Time.valueOf(fin))) return new Response(false, "L'heure de fin doit suivre l'heure de début");
        c.setAutoCommit(false);
        try {
            try (PreparedStatement p = c.prepareStatement("SELECT disponible FROM Salle WHERE id=? FOR UPDATE")) {
                p.setInt(1, salle);
                try (ResultSet rs = p.executeQuery()) {
                    if (!rs.next() || !rs.getBoolean(1)) {
                        c.rollback();
                        return new Response(false, "Salle indisponible");
                    }
                }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT id FROM Reservation WHERE idSalle=? AND date=? AND heureDebut < ? AND heureFin > ? AND statut <> 'ANNULEE' FOR UPDATE")) {
                p.setInt(1, salle);
                p.setString(2, date);
                p.setString(3, fin);
                p.setString(4, debut);
                try (ResultSet rs = p.executeQuery()) {
                    if (rs.next()) {
                        c.rollback();
                        return new Response(false, "Salle déjà réservée pour cet horaire");
                    }
                }
            }
            try (PreparedStatement p = c.prepareStatement("INSERT INTO Reservation (idUtilisateur,idSalle,date,heureDebut,heureFin,motif,statut) VALUES (?,?,?,?,?,?,'CONFIRMEE')")) {
                p.setInt(1, utilisateur);
                p.setInt(2, salle);
                p.setString(3, date);
                p.setString(4, debut);
                p.setString(5, fin);
                p.setString(6, motif);
                p.executeUpdate();
            }
            c.commit();
            return new Response(true, "Réservation ajoutée");
        } catch (SQLException | RuntimeException e) {
            c.rollback();
            throw e;
        }
    }

    private static Response modifier(Connection c, Request r, int utilisateur, String role) throws SQLException {
        int id = Integer.parseInt(r.valeurs.get(0));
        int nouvelleSalle = Integer.parseInt(r.valeurs.get(1));
        String date = r.valeurs.get(2);
        String debut = r.valeurs.get(3);
        String fin = r.valeurs.get(4);
        if (!Time.valueOf(debut).before(Time.valueOf(fin))) return new Response(false, "L'heure de fin doit suivre le début");
        c.setAutoCommit(false);
        try {
            int ancienneSalle;
            try (PreparedStatement p = c.prepareStatement("SELECT idSalle FROM Reservation WHERE id=? AND (idUtilisateur=? OR ?='ADMIN')")) {
                p.setInt(1,id); p.setInt(2,utilisateur); p.setString(3,role);
                try (ResultSet rs=p.executeQuery()) {
                    if (!rs.next()) { c.rollback(); return new Response(false,"Réservation introuvable"); }
                    ancienneSalle=rs.getInt(1);
                }
            }
            try (PreparedStatement p = c.prepareStatement("SELECT id, disponible FROM Salle WHERE id IN (?,?) ORDER BY id FOR UPDATE")) {
                p.setInt(1,ancienneSalle); p.setInt(2,nouvelleSalle);
                boolean disponible=false;
                try (ResultSet rs=p.executeQuery()) {
                    while (rs.next()) if (rs.getInt(1)==nouvelleSalle && rs.getBoolean(2)) disponible=true;
                }
                if (!disponible) { c.rollback(); return new Response(false,"Salle indisponible"); }
            }
            try (PreparedStatement p=c.prepareStatement("SELECT idSalle FROM Reservation WHERE id=? AND (idUtilisateur=? OR ?='ADMIN') FOR UPDATE")) {
                p.setInt(1,id); p.setInt(2,utilisateur); p.setString(3,role);
                try (ResultSet rs=p.executeQuery()) {
                    if (!rs.next() || rs.getInt(1)!=ancienneSalle) { c.rollback(); return new Response(false,"Réservation modifiée entre-temps, réessayez"); }
                }
            }
            try (PreparedStatement p=c.prepareStatement("SELECT id FROM Reservation WHERE idSalle=? AND date=? AND heureDebut < ? AND heureFin > ? AND statut <> 'ANNULEE' AND id<>? FOR UPDATE")) {
                p.setInt(1,nouvelleSalle); p.setString(2,date); p.setString(3,fin); p.setString(4,debut); p.setInt(5,id);
                try (ResultSet rs=p.executeQuery()) {
                    if (rs.next()) { c.rollback(); return new Response(false,"Salle déjà réservée pour cet horaire"); }
                }
            }
            try (PreparedStatement p=c.prepareStatement("UPDATE Reservation SET idSalle=?,date=?,heureDebut=?,heureFin=?,motif=? WHERE id=?")) {
                p.setInt(1,nouvelleSalle); p.setString(2,date); p.setString(3,debut); p.setString(4,fin); p.setString(5,r.valeurs.get(5)); p.setInt(6,id); p.executeUpdate();
            }
            c.commit();
            return new Response(true,"Réservation modifiée");
        } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
    }

    private static Response gererSalle(Connection c, Request r, String role) throws SQLException {
        if (!role.equalsIgnoreCase("ADMIN")) return new Response(false,"Réservé à l'administrateur");
        if (r.operation.equals("SALLE_AJOUT")) {
            try (PreparedStatement p=c.prepareStatement("INSERT INTO Salle(nom,type,capacite,disponible) VALUES(?,?,?,?)")) {
                p.setString(1,r.valeurs.get(0)); p.setString(2,r.valeurs.get(1)); p.setInt(3,Integer.parseInt(r.valeurs.get(2))); p.setBoolean(4,Boolean.parseBoolean(r.valeurs.get(3))); p.executeUpdate();
            }
            return new Response(true,"Salle ajoutée");
        }
        if (r.operation.equals("SALLE_MODIFIER")) {
            try (PreparedStatement p=c.prepareStatement("UPDATE Salle SET nom=?, type=?, capacite=?, disponible=? WHERE id=?")) {
                p.setString(1,r.valeurs.get(1)); p.setString(2,r.valeurs.get(2)); p.setInt(3,Integer.parseInt(r.valeurs.get(3))); p.setBoolean(4,Boolean.parseBoolean(r.valeurs.get(4))); p.setInt(5,Integer.parseInt(r.valeurs.get(0)));
                int n=p.executeUpdate(); return new Response(n>0,n>0?"Salle modifiée":"Salle introuvable");
            }
        }
        try (PreparedStatement p=c.prepareStatement("DELETE FROM Salle WHERE id=?")) {
            p.setInt(1,Integer.parseInt(r.valeurs.get(0))); int n=p.executeUpdate(); return new Response(n>0,n>0?"Salle supprimée":"Salle introuvable");
        }
    }

}
