import javax.swing.*;
import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.ArrayList;

public class TestSaisie {
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                ChoixDate choixDate = new ChoixDate();
                choixDate.setDate(LocalDate.of(2028, 2, 29));
                if (!choixDate.getDate().toString().equals("2028-02-29")) throw new AssertionError("Date incorrecte");
                PanneauReservations panneau = new PanneauReservations(null, new JLabel());
                ArrayList<String[]> salles = new ArrayList<>();
                salles.add(new String[]{"1", "Salle A", "Cours", "30", "1"});
                salles.add(new String[]{"2", "Salle B", "Réunion", "15", "0"});
                panneau.actualiserSalles(salles);
                Field champ = PanneauReservations.class.getDeclaredField("salle");
                champ.setAccessible(true);
                JComboBox<?> liste = (JComboBox<?>) champ.get(panneau);
                if (liste.getItemCount() != 2 || !liste.getItemAt(0).toString().equals("Salle A") || !liste.getItemAt(1).toString().contains("indisponible")) throw new AssertionError("Liste incorrecte");
                liste.setSelectedIndex(1);
                panneau.actualiserSalles(salles);
                if (liste.getSelectedIndex() != 1) throw new AssertionError("Sélection perdue");
                System.out.println("Date et liste de salles : OK");
            } catch (Exception e) { throw new RuntimeException(e); }
        });
    }
}
