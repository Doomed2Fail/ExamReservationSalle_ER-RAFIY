import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private Socket socket;
    private int utilisateur;
    private String role = "";

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    public void run() {
        try (Socket connexion = socket;
             ObjectOutputStream sortie = new ObjectOutputStream(connexion.getOutputStream());
             ObjectInputStream entree = new ObjectInputStream(connexion.getInputStream())) {
            sortie.flush();
            while (true) {
                Request requete = (Request) entree.readObject();
                Response reponse;
                if (requete.operation.equals("AUTH")) {
                    utilisateur = 0;
                    role = "";
                    reponse = ReservationDAO.authentifier(requete);
                    if (reponse.succes) {
                        utilisateur = Integer.parseInt(reponse.lignes.get(0)[0]);
                        role = reponse.lignes.get(0)[1];
                    }
                } else if (utilisateur == 0) {
                    reponse = new Response(false, "Authentification nécessaire");
                } else if (requete.operation.equals("JOURNAL_FICHIER")) {
                    reponse = journaliserFichier(requete);
                } else {
                    reponse = ReservationDAO.executer(requete, utilisateur, role);
                }
                if (!requete.operation.equals("JOURNAL_FICHIER")) {
                    Journal.ecrire(utilisateur, requete.operation, reponse.message);
                }
                sortie.writeObject(reponse);
                sortie.flush();
                sortie.reset();
            }
        } catch (EOFException e) {
            System.out.println("Client déconnecté");
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Connexion interrompue : " + e.getMessage());
        }
    }

    private Response journaliserFichier(Request requete) {
        if (requete.valeurs == null || requete.valeurs.size() != 2) {
            return new Response(false, "Requête de journal invalide");
        }
        String operation = requete.valeurs.get(0);
        if (!"EXPORT_CSV".equals(operation) && !"SAUVEGARDE_BIN".equals(operation) && !"LECTURE_BIN".equals(operation)) {
            return new Response(false, "Opération de fichier inconnue");
        }
        boolean ecrit = Journal.ecrire(utilisateur, operation, requete.valeurs.get(1));
        return new Response(ecrit, ecrit ? "Opération journalisée" : "Impossible d’écrire le journal");
    }
}
