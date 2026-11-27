import java.io.Serializable;
import java.util.ArrayList;

public class Response implements Serializable {
    public boolean succes;
    public String message;
    public ArrayList<String[]> lignes;

    public Response(boolean succes, String message) {
        this.succes = succes;
        this.message = message;
        this.lignes = new ArrayList<>();
    }
}
