import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;

public class StyleInterface {
    public static final Color FOND = new Color(242, 244, 246);
    public static final Color BLANC = new Color(250, 251, 252);
    public static final Color ENCRE = new Color(38, 53, 61);
    public static final Color ACCENT = new Color(33, 110, 125);
    public static final Color LIGNE = new Color(225, 230, 232);
    private static final Font TEXTE = new Font("SansSerif", Font.PLAIN, 13);

    public static void initialiser() {
        try { UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel"); } catch (Exception e) { }
        UIManager.put("control", FOND);
        UIManager.put("nimbusBase", ACCENT);
        UIManager.put("nimbusFocus", new Color(104, 169, 179));
        UIManager.put("text", ENCRE);
        UIManager.put("defaultFont", TEXTE);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));
    }

    public static JLabel titre(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(new Font("SansSerif", Font.BOLD, 17));
        label.setForeground(ENCRE);
        return label;
    }

    public static JLabel sousTitre(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(new Font("SansSerif", Font.PLAIN, 12));
        label.setForeground(new Color(108, 122, 130));
        return label;
    }

    public static JPanel champ(String libelle, JComponent champ) {
        JPanel groupe = new JPanel(new BorderLayout(0, 6));
        groupe.setOpaque(false);
        JLabel label = new JLabel(libelle);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(new Color(95, 110, 117));
        champ.setFont(TEXTE);
        if (champ instanceof JTextField) {
            champ.setBackground(Color.WHITE);
            champ.setForeground(ENCRE);
            champ.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210, 219, 222)), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        }
        groupe.add(label, BorderLayout.NORTH);
        groupe.add(champ, BorderLayout.CENTER);
        return groupe;
    }

    public static void bouton(JButton bouton, boolean principal) {
        bouton.setUI(new BoutonDoux());
        bouton.putClientProperty("principal", principal);
        bouton.setFont(new Font("SansSerif", Font.BOLD, 12));
        bouton.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        bouton.setContentAreaFilled(false);
        bouton.setFocusPainted(false);
        bouton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void onglets(JTabbedPane onglets) {
        onglets.setUI(new OngletsDoux());
        onglets.setFont(new Font("SansSerif", Font.BOLD, 12));
    }

    public static JScrollPane tableau(JTable table) {
        table.setRowHeight(30);
        table.setFont(TEXTE);
        table.setForeground(ENCRE);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(222, 240, 242));
        table.setSelectionForeground(ENCRE);
        table.setGridColor(new Color(239, 242, 243));
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 32));
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 11));
        table.getTableHeader().setForeground(new Color(99, 113, 120));
        table.getTableHeader().setBackground(new Color(248, 250, 250));
        DefaultTableCellRenderer entete = new DefaultTableCellRenderer();
        entete.setOpaque(true);
        entete.setBackground(new Color(248, 250, 250));
        entete.setForeground(new Color(99, 113, 120));
        entete.setFont(new Font("SansSerif", Font.BOLD, 11));
        entete.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, LIGNE), BorderFactory.createEmptyBorder(0, 12, 0, 8)));
        table.getTableHeader().setDefaultRenderer(entete);
        DefaultTableCellRenderer cellules = new DefaultTableCellRenderer();
        cellules.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 8));
        table.setDefaultRenderer(Object.class, cellules);
        JScrollPane defilement = new JScrollPane(table);
        defilement.getViewport().setBackground(Color.WHITE);
        defilement.setBorder(BorderFactory.createLineBorder(LIGNE));
        return defilement;
    }

    public static JPanel espace(String titre, String description, JComponent contenu) {
        JPanel panneau = new JPanel(new BorderLayout(0, 15));
        panneau.setBackground(FOND);
        panneau.setBorder(BorderFactory.createEmptyBorder(16, 20, 18, 20));
        JPanel entete = new JPanel(new BorderLayout(0, 5));
        entete.setOpaque(false);
        entete.add(titre(titre), BorderLayout.NORTH);
        entete.add(sousTitre(description), BorderLayout.SOUTH);
        panneau.add(entete, BorderLayout.NORTH);
        panneau.add(contenu, BorderLayout.CENTER);
        return panneau;
    }

    private static class OngletsDoux extends BasicTabbedPaneUI {
        protected void installDefaults() {
            super.installDefaults();
            tabInsets = new Insets(12, 20, 12, 20);
            contentBorderInsets = new Insets(0, 0, 0, 0);
        }

        protected void paintTabBackground(Graphics g, int placement, int index, int x, int y, int largeur, int hauteur, boolean selectionne) {
            g.setColor(BLANC);
            g.fillRect(x, y, largeur, hauteur);
            if (selectionne) {
                g.setColor(ACCENT);
                g.fillRect(x + 12, y + hauteur - 3, largeur - 24, 3);
            }
        }

        protected void paintTabBorder(Graphics g, int placement, int index, int x, int y, int largeur, int hauteur, boolean selectionne) { }
        protected void paintContentBorder(Graphics g, int placement, int index) { }
        protected void paintFocusIndicator(Graphics g, int placement, Rectangle[] rectangles, int index, Rectangle icon, Rectangle text, boolean selectionne) { }
    }

    private static class BoutonDoux extends BasicButtonUI {
        public void paint(Graphics g, JComponent composant) {
            JButton bouton = (JButton) composant;
            Graphics2D dessin = (Graphics2D) g.create();
            dessin.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            boolean principal = Boolean.TRUE.equals(bouton.getClientProperty("principal"));
            boolean actif = bouton.getModel().isPressed() || bouton.getModel().isRollover();
            Color fond = principal ? (actif ? new Color(27, 93, 105) : ACCENT) : (actif ? new Color(232, 243, 244) : Color.WHITE);
            if (!bouton.isEnabled()) fond = new Color(227, 231, 232);
            dessin.setColor(fond);
            dessin.fillRoundRect(0, 0, composant.getWidth() - 1, composant.getHeight() - 1, 10, 10);
            dessin.setColor(principal ? fond : new Color(215, 224, 226));
            dessin.drawRoundRect(0, 0, composant.getWidth() - 1, composant.getHeight() - 1, 10, 10);
            dessin.dispose();
            bouton.setForeground(principal && bouton.isEnabled() ? Color.WHITE : ENCRE);
            super.paint(g, composant);
        }
    }
}
