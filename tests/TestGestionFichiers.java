import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;

public class TestGestionFichiers {
    public static void main(String[] args) throws Exception {
        File csv = Files.createTempFile("reservations-test-", ".csv").toFile();
        File binaire = Files.createTempFile("reservations-test-", ".bin").toFile();
        File invalide = Files.createTempFile("reservations-invalide-", ".bin").toFile();
        try {
            ArrayList<String[]> reservations = new ArrayList<>();
            reservations.add(new String[]{"1", "2", "3", "2027-02-15", "10:00:00", "11:00:00", "Réunion; \"projet\"", "CONFIRMEE"});
            if (!GestionFichiers.ajouterExtensionCsv(new File("exemple")).getName().equals("exemple.csv")) throw new AssertionError("Extension absente");
            if (!GestionFichiers.ajouterExtensionCsv(new File("exemple.CSV")).getName().equals("exemple.CSV")) throw new AssertionError("Extension dupliquée");
            if (!GestionFichiers.ajouterExtensionBinaire(new File("exemple")).getName().equals("exemple.bin")) throw new AssertionError("Extension binaire absente");
            if (!GestionFichiers.ajouterExtensionBinaire(new File("exemple.BIN")).getName().equals("exemple.BIN")) throw new AssertionError("Extension binaire dupliquée");
            GestionFichiers.exporterCsv(csv, reservations);
            String contenu = Files.readString(csv.toPath(), StandardCharsets.UTF_8);
            if (!contenu.startsWith("\uFEFF")) throw new AssertionError("BOM UTF-8 absent");
            if (!contenu.contains("ID;Utilisateur;Salle;Date;Début;Fin;Motif;Statut") || !contenu.contains("\"Réunion; \"\"projet\"\"\"")) {
                throw new AssertionError("Export CSV incorrect");
            }
            GestionFichiers.sauvegarder(binaire, reservations);
            ArrayList<String[]> lecture = GestionFichiers.lire(binaire);
            if (lecture.size() != 1 || !Arrays.equals(lecture.get(0), reservations.get(0))) {
                throw new AssertionError("Lecture binaire incorrecte");
            }
            try {
                GestionFichiers.lire(invalide);
                throw new AssertionError("Un fichier invalide a été accepté");
            } catch (IOException attendu) {
                System.out.println("Fichier binaire invalide rejeté");
            }
            System.out.println("Export CSV et sauvegarde/lecture binaire : OK");
        } finally {
            Files.deleteIfExists(csv.toPath());
            Files.deleteIfExists(binaire.toPath());
            Files.deleteIfExists(invalide.toPath());
        }
    }
}
