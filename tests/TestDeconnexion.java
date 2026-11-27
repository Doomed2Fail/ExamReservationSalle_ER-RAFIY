import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class TestDeconnexion {
    public static void main(String[] args) throws Exception {
        try (ServerSocket serveur = new ServerSocket(0)) {
            Thread traitement = new Thread(() -> {
                try (Socket connexion = serveur.accept();
                     ObjectOutputStream sortie = new ObjectOutputStream(connexion.getOutputStream());
                     ObjectInputStream entree = new ObjectInputStream(connexion.getInputStream())) {
                    sortie.flush();
                    entree.readObject();
                    sortie.writeObject(new Response(true, "Réponse de test"));
                    sortie.flush();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
            traitement.start();
            try (ReservationClient client = new ReservationClient("localhost", serveur.getLocalPort())) {
                if (!client.envoyer(new Request("TEST")).succes) throw new Exception("Réponse invalide");
                traitement.join();
                try {
                    client.envoyer(new Request("TEST"));
                    throw new Exception("Déconnexion non détectée");
                } catch (java.io.IOException e) {
                    System.out.println("Déconnexion détectée : OK");
                }
            }
        }
    }
}
