import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

public class Journal {
    private static final File FICHIER = new File("logs.txt");

    public static synchronized boolean ecrire(int utilisateur, String operation, String resultat) {
        try {
            ecrireDans(FICHIER, utilisateur, operation, resultat);
            return true;
        } catch (IOException e) {
            System.out.println("Erreur journal : " + e.getMessage());
            return false;
        }
    }

    public static synchronized void ecrireDans(File fichier, int utilisateur, String operation, String resultat) throws IOException {
        try (BufferedWriter sortie = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fichier, true), StandardCharsets.UTF_8))) {
            sortie.write(LocalDateTime.now() + " | " + utilisateur + " | " + nettoyer(operation) + " | " + nettoyer(resultat));
            sortie.newLine();
        }
    }

    private static String nettoyer(String texte) {
        return texte == null ? "" : texte.replace('\n', ' ').replace('\r', ' ');
    }
}
