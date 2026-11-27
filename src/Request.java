import java.io.Serializable;
import java.util.ArrayList;

public class Request implements Serializable {
    public String operation;
    public ArrayList<String> valeurs;

    public Request(String operation, String... valeurs) {
        this.operation = operation;
        this.valeurs = new ArrayList<>();
        for (String valeur : valeurs) this.valeurs.add(valeur);
    }
}
