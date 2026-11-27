import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ReservationClient implements AutoCloseable {
    private Socket socket;
    private ObjectOutputStream sortie;
    private ObjectInputStream entree;

    public ReservationClient(String adresse) throws IOException {
        this(adresse, 5000);
    }

    public ReservationClient(String adresse, int port) throws IOException {
        socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(adresse, port), 5000);
            socket.setSoTimeout(15000);
            sortie = new ObjectOutputStream(socket.getOutputStream());
            sortie.flush();
            entree = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            socket.close();
            throw e;
        }
    }

    public synchronized Response envoyer(Request requete) throws IOException, ClassNotFoundException {
        try {
            sortie.writeObject(requete);
            sortie.flush();
            sortie.reset();
            return (Response) entree.readObject();
        } catch (IOException | ClassNotFoundException e) {
            socket.close();
            throw e;
        }
    }

    public void close() throws IOException {
        socket.close();
    }
}
