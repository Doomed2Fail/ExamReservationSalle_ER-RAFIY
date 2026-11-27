import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Locale;

public class ChoixDate extends JPanel {
    private LocalDate date = LocalDate.now();
    private YearMonth mois = YearMonth.from(date);
    private final JButton valeur = new JButton();
    private final JPopupMenu calendrier = new JPopupMenu();
    private final JPanel contenu = new JPanel(new BorderLayout(4, 4));
    private final JLabel titre = new JLabel("", SwingConstants.CENTER);
    private final JPanel jours = new JPanel(new GridLayout(0, 7, 2, 2));
    private final DateTimeFormatter format = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public ChoixDate() {
        setLayout(new BorderLayout());
        setOpaque(false);
        StyleInterface.bouton(valeur, false);
        valeur.setPreferredSize(new Dimension(140, 38));
        add(valeur, BorderLayout.CENTER);
        JButton precedent = new JButton("‹");
        JButton suivant = new JButton("›");
        JPanel navigation = new JPanel(new BorderLayout());
        navigation.add(precedent, BorderLayout.WEST);
        navigation.add(titre, BorderLayout.CENTER);
        navigation.add(suivant, BorderLayout.EAST);
        contenu.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        contenu.add(navigation, BorderLayout.NORTH);
        contenu.add(jours, BorderLayout.CENTER);
        calendrier.add(contenu);
        precedent.addActionListener(e -> { mois = mois.minusMonths(1); afficherMois(); });
        suivant.addActionListener(e -> { mois = mois.plusMonths(1); afficherMois(); });
        valeur.addActionListener(e -> { mois = YearMonth.from(date); afficherMois(); calendrier.show(valeur, 0, valeur.getHeight()); });
        setDate(date);
    }

    public void setDate(LocalDate date) {
        this.date = date;
        valeur.setText(date.format(format) + "  ▾");
    }

    public LocalDate getDate() { return date; }

    private void afficherMois() {
        titre.setText(mois.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH) + " " + mois.getYear());
        jours.removeAll();
        for (String nom : new String[]{"L", "M", "M", "J", "V", "S", "D"}) jours.add(new JLabel(nom, SwingConstants.CENTER));
        int premierJour = mois.atDay(1).getDayOfWeek().getValue();
        for (int i = 1; i < premierJour; i++) jours.add(new JLabel(""));
        for (int jour = 1; jour <= mois.lengthOfMonth(); jour++) {
            final LocalDate selection = mois.atDay(jour);
            JButton bouton = new JButton(String.valueOf(jour));
            bouton.setMargin(new Insets(4, 4, 4, 4));
            bouton.addActionListener(e -> { setDate(selection); calendrier.setVisible(false); });
            jours.add(bouton);
        }
        jours.revalidate();
        jours.repaint();
        calendrier.pack();
    }
}
