import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ApplicationReservation extends JFrame {
    private ReservationClient client;
    private String role;
    private JTextField email = new JTextField(20);
    private JPasswordField motDePasse = new JPasswordField(20);
    private JLabel message = new JLabel(" ");
    private JButton boutonConnexion = new JButton("Se connecter");
    private boolean operationEnCours;
    private JLabel statistiques = new JLabel(" ");
    private PanneauReservations panneauReservations;
    private PanneauSalles panneauSalles;

    public ApplicationReservation() {
        setTitle("Réservation de salles");
        setSize(1180, 740);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        afficherConnexion();
    }

    private void afficherConnexion() {
        JPanel fond = new JPanel(new GridBagLayout());
        fond.setBackground(StyleInterface.FOND);
        JPanel panneau = new JPanel();
        panneau.setLayout(new BoxLayout(panneau, BoxLayout.Y_AXIS));
        panneau.setBackground(Color.WHITE);
        panneau.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(StyleInterface.LIGNE),
                BorderFactory.createEmptyBorder(25, 30, 25, 30)));

        JLabel nom = StyleInterface.sousTitre("Taha Amine ER-RAFIY");
        JLabel titre = StyleInterface.titre("Connexion");
        JPanel champEmail = StyleInterface.champ("E-mail", email);
        JPanel champMotDePasse = StyleInterface.champ("Mot de passe", motDePasse);
        champEmail.setMaximumSize(new Dimension(300, 70));
        champMotDePasse.setMaximumSize(new Dimension(300, 70));
        StyleInterface.bouton(boutonConnexion, true);
        boutonConnexion.setAlignmentX(Component.LEFT_ALIGNMENT);

        panneau.add(nom);
        panneau.add(Box.createVerticalStrut(10));
        panneau.add(titre);
        panneau.add(Box.createVerticalStrut(20));
        panneau.add(champEmail);
        panneau.add(Box.createVerticalStrut(12));
        panneau.add(champMotDePasse);
        panneau.add(Box.createVerticalStrut(18));
        panneau.add(boutonConnexion);
        panneau.add(Box.createVerticalStrut(8));
        panneau.add(message);
        fond.add(panneau);
        setContentPane(fond);
        boutonConnexion.addActionListener(e -> connecter());
    }

    private void connecter() {
        String adresse = email.getText().trim();
        String mot = new String(motDePasse.getPassword());
        message.setText("Connexion en cours...");
        boutonConnexion.setEnabled(false);
        new SwingWorker<Response, Void>() {
            private ReservationClient tentative;

            protected Response doInBackground() throws Exception {
                tentative = new ReservationClient("localhost");
                try {
                    Response reponse = tentative.envoyer(new Request("AUTH", adresse, mot));
                    if (!reponse.succes) tentative.close();
                    return reponse;
                } catch (Exception e) {
                    tentative.close();
                    throw e;
                }
            }

            protected void done() {
                boutonConnexion.setEnabled(true);
                try {
                    Response r = get();
                    if (r.succes) {
                        client = tentative;
                        role = r.lignes.get(0)[1];
                        motDePasse.setText("");
                        afficherApplication();
                    } else {
                        message.setText(r.message);
                    }
                } catch (Exception ex) {
                    message.setText("Connexion impossible : " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void afficherApplication() {
        JTabbedPane onglets = new JTabbedPane();
        StyleInterface.onglets(onglets);
        onglets.setFont(new Font("SansSerif", Font.BOLD, 12));
        onglets.setBackground(StyleInterface.BLANC);
        onglets.setForeground(StyleInterface.ENCRE);
        JPanel contenuAccueil = new JPanel(new BorderLayout());
        contenuAccueil.setBackground(Color.WHITE);
        contenuAccueil.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(StyleInterface.LIGNE), BorderFactory.createEmptyBorder(30, 30, 30, 30)));
        statistiques.setFont(new Font("SansSerif", Font.BOLD, 18));
        statistiques.setForeground(StyleInterface.ACCENT);
        contenuAccueil.add(statistiques, BorderLayout.NORTH);
        onglets.addTab("Tableau de bord", StyleInterface.espace("Vue d'ensemble", "Retrouvez les chiffres clés de votre espace.", contenuAccueil));
        panneauReservations = new PanneauReservations(this, message);
        panneauSalles = new PanneauSalles(this, message, role);
        onglets.addTab("Réservations", panneauReservations);
        onglets.addTab("Salles", panneauSalles);
        JPanel principal = new JPanel(new BorderLayout());
        principal.setBackground(StyleInterface.FOND);
        JPanel barre = new JPanel(new BorderLayout());
        barre.setBackground(StyleInterface.BLANC);
        barre.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, StyleInterface.LIGNE), BorderFactory.createEmptyBorder(17, 28, 17, 28)));
        JLabel marque = new JLabel("Taha Amine ER-RAFIY");
        marque.setFont(new Font("SansSerif", Font.BOLD, 14));
        marque.setForeground(StyleInterface.ENCRE);
        JLabel utilisateur = StyleInterface.sousTitre(role.equalsIgnoreCase("ADMIN") ? "ESPACE ADMINISTRATEUR" : "ESPACE UTILISATEUR");
        barre.add(marque, BorderLayout.WEST); barre.add(utilisateur, BorderLayout.EAST);
        message.setFont(new Font("SansSerif", Font.PLAIN, 12));
        message.setForeground(new Color(95, 110, 117));
        message.setBorder(BorderFactory.createEmptyBorder(8, 28, 8, 28));
        principal.add(barre, BorderLayout.NORTH);
        principal.add(onglets, BorderLayout.CENTER);
        principal.add(message, BorderLayout.SOUTH);
        setContentPane(principal);
        revalidate(); repaint();
        actualiser();
    }

    void actualiser() {
        if (operationEnCours) return;
        operationEnCours = true;
        message.setText("Chargement...");
        new SwingWorker<Response[], Void>() {
            protected Response[] doInBackground() throws Exception {
                return new Response[]{client.envoyer(new Request("RESERVATIONS")), client.envoyer(new Request("SALLES"))};
            }

            protected void done() {
                operationEnCours = false;
                try {
                    Response[] reponses = get();
                    if (!reponses[0].succes || !reponses[1].succes) {
                        message.setText(!reponses[0].succes ? reponses[0].message : reponses[1].message);
                        return;
                    }
                    remplirTable(panneauReservations.getModele(), reponses[0]);
                    remplirTable(panneauSalles.getModele(), reponses[1]);
                    panneauReservations.actualiserSalles(reponses[1].lignes);
                    statistiques.setText("Salles : " + panneauSalles.getModele().getRowCount() + " | Réservations : " + panneauReservations.getModele().getRowCount());
                    message.setText("Données actualisées");
                } catch (Exception e) {
                    message.setText("Connexion perdue : " + e.getMessage());
                }
            }
        }.execute();
    }

    private void remplirTable(DefaultTableModel modele, Response reponse) {
        modele.setRowCount(0);
        for (String[] ligne : reponse.lignes) modele.addRow(ligne);
    }

    void envoyer(Request requete, boolean rafraichir) {
        if (operationEnCours) {
            message.setText("Une opération est déjà en cours");
            return;
        }
        operationEnCours = true;
        message.setText("Chargement...");
        new SwingWorker<Response, Void>() {
            protected Response doInBackground() throws Exception {
                return client.envoyer(requete);
            }

            protected void done() {
                operationEnCours = false;
                try {
                    Response reponse = get();
                    message.setText(reponse.message);
                    if (rafraichir && reponse.succes) actualiser();
                } catch (Exception e) {
                    message.setText("Connexion perdue : " + e.getMessage());
                }
            }
        }.execute();
    }

    boolean commencerOperationFichier() {
        if (operationEnCours) {
            message.setText("Une opération est déjà en cours");
            return false;
        }
        operationEnCours = true;
        message.setText("Traitement du fichier...");
        return true;
    }

    void terminerOperationFichier() {
        operationEnCours = false;
    }

    boolean journaliserFichier(String operation, String resultat) {
        try {
            return client.envoyer(new Request("JOURNAL_FICHIER", operation, resultat)).succes;
        } catch (Exception e) {
            return false;
        }
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> { StyleInterface.initialiser(); new ApplicationReservation().setVisible(true); }); }
}
