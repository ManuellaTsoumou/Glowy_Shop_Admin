package views;

import dao.CommandeDAO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.util.Map;
import java.util.concurrent.*;

public class DashboardPanel extends JPanel {

    private final CommandeDAO dao = new CommandeDAO();
    private JLabel lblCommandes, lblCa, lblClients, lblMAJ, lblNotif;
    private GraphiqueCommandes graphPanel;
    private int lastCount = -1;
    private ScheduledExecutorService scheduler;

    public DashboardPanel() {
        setBackground(MainFrame.GRIS_DOUX);
        setLayout(new BorderLayout());
        build();
        loadStats();
        startRefresh();
    }

    private void build() {
        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(25, 25, 25, 25));

        // ── Titre de page ────────────────────────────────────
        JLabel titre = new JLabel("Dashboard 📊");
        titre.setFont(new Font("Georgia", Font.BOLD, 24));
        titre.setForeground(MainFrame.GRIS_SOMBRE);
        titre.setAlignmentX(LEFT_ALIGNMENT);
        titre.setBorder(new EmptyBorder(0, 0, 20, 0));

        // ── Notification ─────────────────────────────────────
        lblNotif = new JLabel(" ");
        lblNotif.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblNotif.setOpaque(true);
        lblNotif.setBackground(new Color(255, 235, 238));
        lblNotif.setForeground(MainFrame.ERREUR);
        lblNotif.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, MainFrame.ERREUR),
            new EmptyBorder(10, 15, 10, 15)));
        lblNotif.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        lblNotif.setAlignmentX(LEFT_ALIGNMENT);
        lblNotif.setVisible(false);

        // ── Grille stats (comme .stats-grid) ─────────────────
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 15, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        statsGrid.setAlignmentX(LEFT_ALIGNMENT);

        lblCommandes = statLabel();
        lblCa        = statLabel();
        lblClients   = statLabel();

        statsGrid.add(statCard("🛒", "Commandes aujourd'hui", lblCommandes));
        statsGrid.add(statCard("💰", "Chiffre d'affaires total", lblCa));
        statsGrid.add(statCard("👤", "Clients inscrits", lblClients));

        // ── Carte de bienvenue ────────────────────────────────
        JPanel welcome = card();
        welcome.setLayout(new BorderLayout(15, 0));
        welcome.setMaximumSize(new Dimension(Integer.MAX_VALUE, 110));
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JLabel icon = new JLabel("🌸");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));

        JLabel wTitre = new JLabel("Bienvenue sur Glowy_Shop Admin !");
        wTitre.setFont(new Font("Georgia", Font.BOLD, 17));
        wTitre.setForeground(MainFrame.ROSE_PROFOND);

        JLabel wSub = new JLabel("Gérez vos produits, commandes et statistiques depuis ce panel.");
        wSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        wSub.setForeground(new Color(85, 85, 85));

        lblMAJ = new JLabel("Dernière MàJ : —");
        lblMAJ.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblMAJ.setForeground(new Color(136, 136, 136));

        JPanel wTexts = new JPanel();
        wTexts.setOpaque(false);
        wTexts.setLayout(new BoxLayout(wTexts, BoxLayout.Y_AXIS));
        wTexts.add(wTitre);
        wTexts.add(Box.createVerticalStrut(5));
        wTexts.add(wSub);
        wTexts.add(Box.createVerticalStrut(6));
        wTexts.add(lblMAJ);

        welcome.add(icon,   BorderLayout.WEST);
        welcome.add(wTexts, BorderLayout.CENTER);

        // ── Bouton rafraîchir ─────────────────────────────────
        JButton btnRefresh = btnPrimary("🔄  Rafraîchir les stats");
        btnRefresh.setAlignmentX(LEFT_ALIGNMENT);
        btnRefresh.addActionListener(e -> loadStats());

        // ── Assembly ──────────────────────────────────────────
        // ── Graphique commandes ──────────────────────────────────
        graphPanel = new GraphiqueCommandes();
        graphPanel.setAlignmentX(LEFT_ALIGNMENT);
        graphPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 220));

        content.add(titre);
        content.add(lblNotif);
        content.add(Box.createVerticalStrut(12));
        content.add(statsGrid);
        content.add(Box.createVerticalStrut(18));
        content.add(graphPanel);
        content.add(Box.createVerticalStrut(18));
        content.add(welcome);
        content.add(Box.createVerticalStrut(18));
        content.add(btnRefresh);

        add(content, BorderLayout.CENTER);
    }

    private JLabel statLabel() {
        JLabel l = new JLabel("—");
        l.setFont(new Font("Georgia", Font.BOLD, 34));
        l.setForeground(MainFrame.ROSE_PROFOND);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        return l;
    }

    private JPanel statCard(String icon, String label, JLabel value) {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 6));

        JLabel iconLbl = new JLabel(icon, SwingConstants.CENTER);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel labelLbl = new JLabel(label, SwingConstants.CENTER);
        labelLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelLbl.setForeground(new Color(136, 136, 136));

        value.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel center = new JPanel(new GridLayout(2, 1, 0, 4));
        center.setOpaque(false);
        center.add(value);
        center.add(labelLbl);

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(center,  BorderLayout.CENTER);
        return card;
    }

    // ── Composants partagés ──────────────────────────────────
    static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(MainFrame.BLANC);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.ROSE_PALE, 2),
            new EmptyBorder(18, 18, 18, 18)));
        return p;
    }

    static JButton btnPrimary(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(MainFrame.ROSE_PROFOND);
        b.setForeground(MainFrame.BLANC);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                b.setBackground(new Color(173, 20, 87));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                b.setBackground(MainFrame.ROSE_PROFOND);
            }
        });
        return b;
    }

    static JButton btnSecondary(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(MainFrame.ROSE_PALE);
        b.setForeground(MainFrame.ROSE_PROFOND);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        return b;
    }

    static JButton btnDanger(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(MainFrame.ERREUR);
        b.setForeground(MainFrame.BLANC);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        return b;
    }

    static JButton btnWarning(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(new Color(230, 81, 0));
        b.setForeground(MainFrame.BLANC);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 20, 9, 20));
        return b;
    }

    // ── Chargement stats ─────────────────────────────────────
    public void loadStats() {
        SwingUtilities.invokeLater(() -> {
            int    nb = dao.getNbCommandesAujourdhui();
            double ca = dao.getCaTotal();
            int    cl = dao.getNbClients();

            lblCommandes.setText(String.valueOf(nb));
            lblCa.setText(String.format("%.2f €", ca));
            lblClients.setText(String.valueOf(cl));

            graphPanel.setData(dao.getCommandesParJour(14));

            if (lastCount >= 0 && nb > lastCount) {
                lblNotif.setText("  🔔  " + (nb - lastCount) + " nouvelle(s) commande(s) aujourd'hui !");
                lblNotif.setVisible(true);
                new Timer(8000, e -> lblNotif.setVisible(false)) {{ setRepeats(false); start(); }};
            }
            lastCount = nb;

            java.time.LocalTime t = java.time.LocalTime.now();
            lblMAJ.setText(String.format("Dernière MàJ : %02d:%02d:%02d", t.getHour(), t.getMinute(), t.getSecond()));
        });
    }

    private void startRefresh() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r); t.setDaemon(true); return t;
        });
        scheduler.scheduleAtFixedRate(this::loadStats, 30, 30, TimeUnit.SECONDS);
    }
}
