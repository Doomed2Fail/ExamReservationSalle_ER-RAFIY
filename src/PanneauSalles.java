import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PanneauSalles extends JPanel {
    private final ApplicationReservation application;
    private final JLabel message;
    private final String role;
    private DefaultTableModel salles = new DefaultTableModel(new String[]{"ID", "Nom", "Type", "Capacité", "Disponible"}, 0) {
        public boolean isCellEditable(int ligne, int colonne) { return false; }
    };
    private JTable tableSalles = new JTable(salles);
    private JTextField nomSalle = new JTextField(10);
    private JTextField typeSalle = new JTextField(8);
    private JTextField capacite = new JTextField(4);
    private JCheckBox disponible = new JCheckBox("Disponible", true);

    public PanneauSalles(ApplicationReservation application, JLabel message, String role) {
        this.application = application;
        this.message = message;
        this.role = role;
        creerSalles();
    }

    public DefaultTableModel getModele() {
        return salles;
    }

    private void creerSalles() {
        setLayout(new BorderLayout());
        setBackground(StyleInterface.FOND);
        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setOpaque(false);
        if (role.equalsIgnoreCase("ADMIN")) {
            JPanel formulaire = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
            formulaire.setBackground(StyleInterface.BLANC);
            formulaire.setBorder(BorderFactory.createLineBorder(StyleInterface.LIGNE));
            formulaire.add(StyleInterface.champ("NOM DE LA SALLE", nomSalle));
            formulaire.add(StyleInterface.champ("TYPE", typeSalle));
            formulaire.add(StyleInterface.champ("CAPACITÉ", capacite));
            disponible.setOpaque(false);
            formulaire.add(disponible);
            JButton ajouter = new JButton("Ajouter"); JButton modifier = new JButton("Modifier"); JButton supprimer = new JButton("Supprimer");
            StyleInterface.bouton(ajouter, true); StyleInterface.bouton(modifier, false); StyleInterface.bouton(supprimer, false);
            formulaire.add(ajouter); formulaire.add(modifier); formulaire.add(supprimer);
            contenu.add(formulaire, BorderLayout.NORTH);
            ajouter.addActionListener(e -> application.envoyer(new Request("SALLE_AJOUT", nomSalle.getText(), typeSalle.getText(), capacite.getText(), String.valueOf(disponible.isSelected())),true));
            modifier.addActionListener(e -> { String id=idSelectionne(tableSalles,salles); if(id!=null) application.envoyer(new Request("SALLE_MODIFIER",id,nomSalle.getText(),typeSalle.getText(),capacite.getText(),String.valueOf(disponible.isSelected())),true); });
            supprimer.addActionListener(e -> { String id=idSelectionne(tableSalles,salles); if(id!=null) application.envoyer(new Request("SALLE_SUPPRIMER",id),true); });
            tableSalles.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && tableSalles.getSelectedRow()>=0) {
                    int l=tableSalles.convertRowIndexToModel(tableSalles.getSelectedRow());
                    nomSalle.setText(valeur(salles,l,1)); typeSalle.setText(valeur(salles,l,2)); capacite.setText(valeur(salles,l,3));
                    disponible.setSelected(valeur(salles,l,4).equals("1") || valeur(salles,l,4).equalsIgnoreCase("true"));
                }
            });
        }
        contenu.add(StyleInterface.tableau(tableSalles), BorderLayout.CENTER);
        add(StyleInterface.espace("Salles", "Consultez et gérez les espaces disponibles.", contenu), BorderLayout.CENTER);
    }

    private String valeur(DefaultTableModel m,int l,int c) { Object v=m.getValueAt(l,c); return v==null?"":v.toString(); }
    private String idSelectionne(JTable t, DefaultTableModel m) {
        if(t.getSelectedRow()<0) { message.setText("Sélectionne une ligne"); return null; }
        return valeur(m,t.convertRowIndexToModel(t.getSelectedRow()),0);
    }

}
