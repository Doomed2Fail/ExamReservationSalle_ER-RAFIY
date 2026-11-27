import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.Calendar;
import java.time.LocalDate;
import java.text.SimpleDateFormat;
import java.text.ParseException;

public class PanneauReservations extends JPanel {
    private final ApplicationReservation application;
    private final JLabel message;
    private DefaultTableModel reservations = new DefaultTableModel(new String[]{"ID", "Utilisateur", "Salle", "Date", "Début", "Fin", "Motif", "Statut"}, 0) {
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private JTable table = new JTable(reservations);
    private JComboBox<SalleChoix> salle = new JComboBox<>();
    private ChoixDate date = new ChoixDate();
    private JSpinner debut = creerHeure(9);
    private JSpinner fin = creerHeure(10);
    private JTextField motif = new JTextField(10);
    private TableRowSorter<DefaultTableModel> filtre = new TableRowSorter<>(reservations);

    public PanneauReservations(ApplicationReservation application, JLabel message) {
        this.application = application;
        this.message = message;
        creerReservations();
    }

    public DefaultTableModel getModele() {
        return reservations;
    }

    private void creerReservations() {
        setLayout(new BorderLayout());
        setBackground(StyleInterface.FOND);
        JPanel formulaire = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        formulaire.setOpaque(false);
        salle.setPreferredSize(new Dimension(160, 36));
        formulaire.add(StyleInterface.champ("SALLE", salle));
        formulaire.add(StyleInterface.champ("DATE", date));
        formulaire.add(StyleInterface.champ("DÉBUT", debut));
        formulaire.add(StyleInterface.champ("FIN", fin));
        formulaire.add(StyleInterface.champ("MOTIF", motif));
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        boutons.setOpaque(false);
        JButton ajouter = new JButton("Ajouter"); JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer"); JButton annuler = new JButton("Annuler réservation"); JButton actualiser = new JButton("Actualiser");
        JButton csv = new JButton("Exporter CSV"); JButton sauvegarder = new JButton("Sauvegarder binaire");
        JButton lire = new JButton("Lire binaire"); JTextField recherche = new JTextField(10); JButton chercher = new JButton("Rechercher");
        for (JButton bouton : new JButton[]{ajouter, modifier, supprimer, annuler, actualiser, csv, sauvegarder, lire, chercher}) StyleInterface.bouton(bouton, bouton == ajouter);
        boutons.add(ajouter); boutons.add(modifier); boutons.add(supprimer); boutons.add(annuler); boutons.add(actualiser);
        JPanel fichiers = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        fichiers.setOpaque(false);
        fichiers.add(csv); fichiers.add(sauvegarder); fichiers.add(lire);
        fichiers.add(StyleInterface.champ("RECHERCHE", recherche)); fichiers.add(chercher);
        JPanel commandes = new JPanel();
        commandes.setLayout(new BoxLayout(commandes, BoxLayout.Y_AXIS));
        commandes.setBackground(StyleInterface.BLANC);
        commandes.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StyleInterface.LIGNE), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        commandes.add(formulaire); commandes.add(boutons); commandes.add(fichiers);
        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setOpaque(false);
        contenu.add(commandes, BorderLayout.NORTH);
        table.setRowSorter(filtre);
        contenu.add(StyleInterface.tableau(table), BorderLayout.CENTER);
        add(StyleInterface.espace("Réservations", "Gérez les créneaux et consultez les réservations.", contenu), BorderLayout.CENTER);
        ajouter.addActionListener(e -> envoyerReservation(false));
        modifier.addActionListener(e -> {
            envoyerReservation(true);
        });
        supprimer.addActionListener(e -> {
            String id = idSelectionne(table, reservations);
            if (id != null) application.envoyer(new Request("SUPPRIMER", id), true);
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow()>=0) {
                int l=table.convertRowIndexToModel(table.getSelectedRow());
                choisirSalle(valeur(reservations,l,2));
                try {
                    date.setDate(LocalDate.parse(valeur(reservations,l,3)));
                    debut.setValue(new SimpleDateFormat("HH:mm:ss").parse(valeur(reservations,l,4)));
                    fin.setValue(new SimpleDateFormat("HH:mm:ss").parse(valeur(reservations,l,5)));
                } catch (Exception ex) { message.setText("Date ou heure invalide dans la réservation"); }
                motif.setText(valeur(reservations,l,6));
            }
        });
        annuler.addActionListener(e -> { String id=idSelectionne(table,reservations); if(id!=null) application.envoyer(new Request("ANNULER",id),true); });
        actualiser.addActionListener(e -> application.actualiser());
        chercher.addActionListener(e -> filtre.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(recherche.getText()))));
        csv.addActionListener(e -> fichier("csv")); sauvegarder.addActionListener(e -> fichier("sauver")); lire.addActionListener(e -> fichier("lire"));
    }

    private static JSpinner creerHeure(int heure) {
        Calendar calendrier = Calendar.getInstance();
        calendrier.set(Calendar.HOUR_OF_DAY, heure);
        calendrier.set(Calendar.MINUTE, 0);
        calendrier.set(Calendar.SECOND, 0);
        JSpinner champ = new JSpinner(new SpinnerDateModel(calendrier.getTime(), null, null, Calendar.MINUTE));
        JSpinner.DateEditor editeur = new JSpinner.DateEditor(champ, "HH:mm");
        editeur.getFormat().setLenient(false);
        champ.setEditor(editeur);
        champ.setPreferredSize(new Dimension(92, 36));
        return champ;
    }

    public void actualiserSalles(ArrayList<String[]> lignes) {
        SalleChoix choix = (SalleChoix) salle.getSelectedItem();
        String id = choix == null ? null : choix.id;
        salle.removeAllItems();
        for (String[] ligne : lignes) {
            boolean disponible = "1".equals(ligne[4]) || "true".equalsIgnoreCase(ligne[4]);
            salle.addItem(new SalleChoix(ligne[0], ligne[1], disponible));
        }
        if (id != null) choisirSalle(id);
    }

    private void choisirSalle(String id) {
        for (int i = 0; i < salle.getItemCount(); i++) {
            if (salle.getItemAt(i).id.equals(id)) { salle.setSelectedIndex(i); return; }
        }
    }

    private void envoyerReservation(boolean modification) {
        SalleChoix choix = (SalleChoix) salle.getSelectedItem();
        if (choix == null) { message.setText("Choisissez une salle"); return; }
        if (!choix.disponible) { message.setText("Cette salle est indisponible"); return; }
        try {
            debut.commitEdit();
            fin.commitEdit();
            SimpleDateFormat format = new SimpleDateFormat("HH:mm:ss");
            String heureDebut = format.format((Date) debut.getValue());
            String heureFin = format.format((Date) fin.getValue());
            if (heureDebut.compareTo(heureFin) >= 0) { message.setText("L'heure de fin doit être après l'heure de début"); return; }
            String id = modification ? idSelectionne(table, reservations) : null;
            if (modification && id == null) return;
            if (modification) application.envoyer(new Request("MODIFIER", id, choix.id, date.getDate().toString(), heureDebut, heureFin, motif.getText()), true);
            else application.envoyer(new Request("AJOUT", choix.id, date.getDate().toString(), heureDebut, heureFin, motif.getText()), true);
        } catch (ParseException e) { message.setText("Saisissez une heure valide"); }
    }

    private static class SalleChoix {
        private final String id;
        private final String nom;
        private final boolean disponible;
        SalleChoix(String id, String nom, boolean disponible) { this.id = id; this.nom = nom; this.disponible = disponible; }
        public String toString() { return nom + (disponible ? "" : " (indisponible)"); }
    }

    private String valeur(DefaultTableModel m,int l,int c) { Object v=m.getValueAt(l,c); return v==null?"":v.toString(); }
    private String idSelectionne(JTable t, DefaultTableModel m) {
        if(t.getSelectedRow()<0) { message.setText("Sélectionne une ligne"); return null; }
        return valeur(m,t.convertRowIndexToModel(t.getSelectedRow()),0);
    }

    private void fichier(String action) {
        JFileChooser choix = new JFileChooser();
        if (action.equals("csv")) choix.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers CSV (*.csv)", "csv"));
        else choix.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Fichiers binaires (*.bin)", "bin"));
        int resultat = action.equals("lire") ? choix.showOpenDialog(this) : choix.showSaveDialog(this);
        if(resultat != JFileChooser.APPROVE_OPTION) return;
        File selection = choix.getSelectedFile();
        final File fichier = action.equals("csv") ? GestionFichiers.ajouterExtensionCsv(selection)
                : action.equals("sauver") ? GestionFichiers.ajouterExtensionBinaire(selection) : selection;
        if (!action.equals("lire") && fichier.exists()) {
            int confirmation = JOptionPane.showConfirmDialog(this, "Le fichier existe déjà. Voulez-vous le remplacer ?", "Confirmer", JOptionPane.YES_NO_OPTION);
            if (confirmation != JOptionPane.YES_OPTION) return;
        }
        if (!application.commencerOperationFichier()) return;
        ArrayList<String[]> lignes=new ArrayList<>();
        for(int i=0;i<reservations.getRowCount();i++) {
            String[] ligne=new String[reservations.getColumnCount()];
            for(int j=0;j<ligne.length;j++) ligne[j]=valeur(reservations,i,j);
            lignes.add(ligne);
        }
        new SwingWorker<ArrayList<String[]>,Void>() {
            private boolean journalise;

            protected ArrayList<String[]> doInBackground() throws Exception {
                String operation;
                if (action.equals("csv")) operation = "EXPORT_CSV";
                else if (action.equals("sauver")) operation = "SAUVEGARDE_BIN";
                else operation = "LECTURE_BIN";
                String resultat = "Échec";
                try {
                    ArrayList<String[]> lecture = null;
                    if (action.equals("csv")) {
                        GestionFichiers.exporterCsv(fichier, lignes);
                    } else if (action.equals("sauver")) {
                        GestionFichiers.sauvegarder(fichier, lignes);
                    } else {
                        lecture = GestionFichiers.lire(fichier);
                    }
                    resultat = "Réussi";
                    return lecture;
                } finally {
                    journalise = application.journaliserFichier(operation, resultat);
                }
            }

            protected void done() {
                application.terminerOperationFichier();
                try {
                    ArrayList<String[]> lecture = get();
                    if (lecture != null) {
                        reservations.setRowCount(0);
                        for (String[] ligne : lecture) reservations.addRow(ligne);
                    }
                    message.setText("Fichier traité : " + fichier.getName() + (journalise ? "" : " (journal indisponible)"));
                } catch (Exception e) {
                    message.setText("Erreur fichier : " + e.getMessage() + (journalise ? "" : " (journal indisponible)"));
                }
            }
        }.execute();
    }

}
