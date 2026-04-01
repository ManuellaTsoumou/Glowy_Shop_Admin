package views;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JTabbedPane tabbedPane;
    private DashboardPanel dashboardPanel;
    private ProduitPanel produitPanel;
    private CommandePanel commandePanel;

    public MainFrame() {
        setTitle("🌸 Glowy_Shop Admin");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        initComponents();
        applyTheme();
    }

    private void initComponents() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(194, 24, 91));
        header.setPreferredSize(new Dimension(1200, 60));

        JLabel title = new JLabel("  🌸 Glowy_Shop — Panel Administrateur");
        title.setFont(new Font("Georgia", Font.BOLD, 20));
        title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        // Onglets
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        dashboardPanel  = new DashboardPanel();
        produitPanel    = new ProduitPanel();
        commandePanel   = new CommandePanel();

        tabbedPane.addTab("📊 Dashboard",   dashboardPanel);
        tabbedPane.addTab("📦 Produits",    produitPanel);
        tabbedPane.addTab("🛒 Commandes",   commandePanel);

        // Layout principal
        setLayout(new BorderLayout());
        add(header,      BorderLayout.NORTH);
        add(tabbedPane,  BorderLayout.CENTER);
    }

    private void applyTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Erreur theme : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}