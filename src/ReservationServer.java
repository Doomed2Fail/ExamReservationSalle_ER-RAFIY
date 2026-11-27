import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ReservationServer {
    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 5000;
        try (ServerSocket serveur = new ServerSocket(port)) {
            System.out.println("Serveur démarré sur le port " + port);
            while (true) {
                Socket client = serveur.accept();
                new Thread(new ClientHandler(client)).start();
            }
        } catch (IOException e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
    }
}
