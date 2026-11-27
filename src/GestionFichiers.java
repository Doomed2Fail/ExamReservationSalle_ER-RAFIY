import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class GestionFichiers {
    public static void exporterCsv(File fichier, ArrayList<String[]> reservations) throws IOException {
        try (BufferedWriter sortie = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(fichier), StandardCharsets.UTF_8))) {
            sortie.write("\uFEFF");
            sortie.write("ID;Utilisateur;Salle;Date;Début;Fin;Motif;Statut");
            sortie.newLine();
            for (String[] reservation : reservations) {
                for (int i = 0; i < reservation.length; i++) {
                    if (i > 0) sortie.write(";");
                    sortie.write("\"" + reservation[i].replace("\"", "\"\"") + "\"");
                }
                sortie.newLine();
            }
        }
    }

    public static File ajouterExtensionCsv(File fichier) {
        if (fichier.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".csv")) return fichier;
        return new File(fichier.getParentFile(), fichier.getName() + ".csv");
    }

    public static File ajouterExtensionBinaire(File fichier) {
        if (fichier.getName().toLowerCase(java.util.Locale.ROOT).endsWith(".bin")) return fichier;
        return new File(fichier.getParentFile(), fichier.getName() + ".bin");
    }

    public static void sauvegarder(File fichier, ArrayList<String[]> reservations) throws IOException {
        try (ObjectOutputStream sortie = new ObjectOutputStream(new FileOutputStream(fichier))) {
            sortie.writeObject(reservations);
        }
    }

    public static ArrayList<String[]> lire(File fichier) throws IOException, ClassNotFoundException {
        try (FileInputStream fichierEntree = new FileInputStream(fichier);
             ObjectInputStream entree = new ObjectInputStream(fichierEntree)) {
            Object objet = entree.readObject();
            if (!(objet instanceof ArrayList<?>)) throw new IOException("Fichier invalide");
            ArrayList<String[]> reservations = new ArrayList<>();
            for (Object element : (ArrayList<?>) objet) {
                if (!(element instanceof String[]) || ((String[]) element).length != 8) {
                    throw new IOException("Fichier invalide");
                }
                reservations.add((String[]) element);
            }
            return reservations;
        }
    }
}

