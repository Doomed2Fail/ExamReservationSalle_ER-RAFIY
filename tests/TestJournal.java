import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

public class TestJournal {
    public static void main(String[] args) throws Exception {
        File fichier = Files.createTempFile("journal-test-", ".txt").toFile();
        try {
            Journal.ecrireDans(fichier, 12, "EXPORT_CSV", "Réussi");
            Journal.ecrireDans(fichier, 12, "SAUVEGARDE_BIN", "Échec\nligne suivante");
            List<String> lignes = Files.readAllLines(fichier.toPath(), StandardCharsets.UTF_8);
            if (lignes.size() != 2 || !lignes.get(0).contains(" | 12 | EXPORT_CSV | Réussi") || !lignes.get(1).contains(" | 12 | SAUVEGARDE_BIN | Échec ligne suivante")) {
                throw new AssertionError("Journal incorrect : " + lignes);
            }
            System.out.println("Journal : date, utilisateur, opération et résultat OK");
        } finally {
            Files.deleteIfExists(fichier.toPath());
        }
    }
}
