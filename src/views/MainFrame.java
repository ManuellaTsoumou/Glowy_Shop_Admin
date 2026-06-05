package views;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class MainFrame extends JFrame {

    // ── Palette identique au CSS du site ──────────────────────
    static final Color ROSE_PROFOND = new Color(194, 24, 91);
    static final Color ROSE_PALE    = new Color(252, 228, 236);
    static final Color ROSE_MEDIUM  = new Color(244, 143, 177);
    static final Color BLANC        = Color.WHITE;
    static final Color GRIS_SOMBRE  = new Color(33, 33, 33);
    static final Color GRIS_DOUX    = new Color(245, 245, 245);
    static final Color SUCCES       = new Color(46, 125, 50);
    static final Color ERREUR       = new Color(198, 40, 40);

    static final Font FONT_TITRE = new Font("Georgia", Font.BOLD, 14);
    static final Font FONT_CORPS = new Font("Segoe UI", Font.PLAIN, 13);

    private final CardLayout cardLayout  = new CardLayout();
    private final JPanel     contentArea = new JPanel(cardLayout);
    private JButton          btnActif;

    private DashboardPanel dashboardPanel;
    private ProduitPanel   produitPanel;
    private CommandePanel  commandePanel;
    private String         adminNom;

    public MainFrame() { this("Administrateur"); }

    public MainFrame(String adminNom) {
        this.adminNom = adminNom;
        setTitle("🌸 Glowy_Shop — Administration");
        setSize(1250, 780);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        build();
    }

    private void build() {
        setLayout(new BorderLayout());

        // ── Navbar (comme le site) ───────────────────────────
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(BLANC);
        navbar.setBorder(BorderFactory.createCompoundBorder(
            new MatteBorder(0, 0, 2, 0, ROSE_PALE),
            new EmptyBorder(12, 20, 12, 20)));

        JLabel brand = new JLabel("🌸 Glowy_Shop");
        brand.setFont(new Font("Georgia", Font.BOLD, 20));
        brand.setForeground(ROSE_PROFOND);

        JLabel subtitle = new JLabel("Panel Administrateur");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(136, 136, 136));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandBox.setOpaque(false);
        brandBox.add(brand);
        brandBox.add(subtitle);

        // Info admin connecté + déconnexion
        JPanel rightBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightBar.setOpaque(false);
        JLabel lblAdmin = new JLabel("👤 " + adminNom);
        lblAdmin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAdmin.setForeground(new Color(85, 85, 85));
        JButton btnDeconnexion = new JButton("Déconnexion");
        btnDeconnexion.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnDeconnexion.setForeground(MainFrame.ROSE_PROFOND);
        btnDeconnexion.setBorderPainted(false);
        btnDeconnexion.setContentAreaFilled(false);
        btnDeconnexion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDeconnexion.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        rightBar.add(lblAdmin);
        rightBar.add(new JSeparator(JSeparator.VERTICAL));
        rightBar.add(btnDeconnexion);

        navbar.add(brandBox, BorderLayout.WEST);
        navbar.add(rightBar, BorderLayout.EAST);

        // ── Sidebar (comme .admin-sidebar) ─────────────────
        JPanel sidebar = new JPanel();
        sidebar.setBackground(GRIS_SOMBRE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BorderLayout());

        JPanel nav = new JPanel();
        nav.setBackground(GRIS_SOMBRE);
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBorder(new EmptyBorder(20, 10, 20, 10));

        JLabel navTitre = new JLabel("  Administration");
        navTitre.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        navTitre.setForeground(new Color(136, 136, 136));
        navTitre.setAlignmentX(LEFT_ALIGNMENT);
        navTitre.setBorder(new EmptyBorder(0, 0, 10, 0));
        nav.add(navTitre);

        JButton btnDash = navBtn("📊  Dashboard");
        JButton btnProd = navBtn("📦  Produits");
        JButton btnCmd  = navBtn("🛒  Commandes");

        nav.add(btnDash); nav.add(Box.createVerticalStrut(3));
        nav.add(btnProd); nav.add(Box.createVerticalStrut(3));
        nav.add(btnCmd);  nav.add(Box.createVerticalStrut(20));

        // Séparateur
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(60, 60, 60));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        nav.add(sep);
        nav.add(Box.createVerticalStrut(15));

        JButton btnSite = navBtn("← Retour au site");
        btnSite.setForeground(new Color(170, 170, 170));
        btnSite.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        nav.add(btnSite);

        sidebar.add(nav, BorderLayout.CENTER);

        // ── Contenu (comme .admin-content) ─────────────────
        dashboardPanel = new DashboardPanel();
        produitPanel   = new ProduitPanel();
        commandePanel  = new CommandePanel();

        contentArea.setBackground(GRIS_DOUX);
        contentArea.add(dashboardPanel, "dashboard");
        contentArea.add(produitPanel,   "produits");
        contentArea.add(commandePanel,  "commandes");

        btnDash.addActionListener(e -> activer(btnDash, "dashboard"));
        btnProd.addActionListener(e -> activer(btnProd, "produits"));
        btnCmd.addActionListener(e  -> activer(btnCmd,  "commandes"));

        JPanel body = new JPanel(new BorderLayout());
        body.add(sidebar,     BorderLayout.WEST);
        body.add(contentArea, BorderLayout.CENTER);

        add(navbar, BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);

        activer(btnDash, "dashboard");
    }

    private JButton navBtn(String label) {
        JButton btn = new JButton(label);
        btn.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        btn.setForeground(new Color(204, 204, 204));
        btn.setBackground(GRIS_SOMBRE);
        btn.setOpaque(true);
        btn.setContentAreaFilled(true);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(new EmptyBorder(9, 14, 9, 14));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn != btnActif) btn.setBackground(ROSE_PROFOND);
            }
            public void mouseExited(MouseEvent e) {
                if (btn != btnActif) btn.setBackground(GRIS_SOMBRE);
            }
        });
        return btn;
    }

    private void activer(JButton btn, String card) {
        if (btnActif != null) {
            btnActif.setBackground(GRIS_SOMBRE);
            btnActif.setForeground(new Color(204, 204, 204));
        }
        btnActif = btn;
        btn.setBackground(ROSE_PROFOND);
        btn.setForeground(BLANC);
        cardLayout.show(contentArea, card);
        if (card.equals("dashboard")) dashboardPanel.loadStats();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
