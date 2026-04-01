package views;

import dao.CommandeDAO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private CommandeDAO commandeDAO = new CommandeDAO();

    private JLabel lblCommandes;
    private JLabel lblCa;
    private JLabel lblClients;

    public DashboardPanel() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initComponents();
        loadStats();
    }

    private void initComponents() {
        // Titre
        JLabel titre = new JLabel("📊 Dashboard");
        titre.setFont(new Font("Georgia", Font.BOLD, 24));
        titre.setForeground(new Color(194, 24, 91));
        titre.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(titre, BorderLayout.NORTH);

        // Grille de stats
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 20, 0));
        statsGrid.setBackground(new Color(245, 245, 245));

        lblCommandes = new JLabel("0", SwingConstants.CENTER);
        lblCa        = new JLabel("0 €", SwingConstants.CENTER);
        lblClients   = new JLabel("0", SwingConstants.CENTER);

        statsGrid.add(createStatCard("Commandes aujourd'hui", lblCommandes, "🛒"));
        statsGrid.add(createStatCard("Chiffre d'affaires total", lblCa, "💰"));
        statsGrid.add(createStatCard("Clients inscrits", lblClients, "👤"));

        // Panel centre
        JPanel centre = new JPanel(new BorderLayout());
        centre.setBackground(new Color(245, 245, 245));

        JPanel statsWrapper = new JPanel(new BorderLayout());
        statsWrapper.setBackground(new Color(245, 245, 245));
        statsWrapper.setPreferredSize(new Dimension(0, 160));
        statsWrapper.add(statsGrid, BorderLayout.CENTER);

        centre.add(statsWrapper, BorderLayout.NORTH);

        // Message de bienvenue
        JPanel welcomeCard = new JPanel(new BorderLayout());
        welcomeCard.setBackground(Color.WHITE);
        welcomeCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(252, 228, 236), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel welcomeText = new JLabel(
            "<html><h2 style='color:#C2185B;font-family:Georgia'>Bienvenue sur Glowy_Shop Admin 🌸</h2>" +
            "<p style='color:#555;font-size:13px'>Gérez vos produits, commandes et statistiques depuis ce panel.</p>" +
            "<br><p style='color:#888;font-size:12px'>Utilisez les onglets ci-dessus pour naviguer.</p></html>"
        );
        welcomeCard.add(welcomeText, BorderLayout.CENTER);

        // Bouton rafraîchir
        JButton btnRefresh = new JButton("🔄 Rafraîchir les stats");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setBackground(new Color(194, 24, 91));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> loadStats());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.setBackground(new Color(245, 245, 245));
        bottomPanel.add(btnRefresh);

        centre.add(welcomeCard, BorderLayout.CENTER);
        centre.add(bottomPanel, BorderLayout.SOUTH);

        add(centre, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String label, JLabel valueLabel, String icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(252, 228, 236), 2),
            new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 30));

        valueLabel.setFont(new Font("Georgia", Font.BOLD, 32));
        valueLabel.setForeground(new Color(194, 24, 91));

        JLabel labelText = new JLabel(label, SwingConstants.CENTER);
        labelText.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        labelText.setForeground(new Color(136, 136, 136));

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setBackground(Color.WHITE);
        textPanel.add(valueLabel);
        textPanel.add(labelText);

        card.add(iconLabel,  BorderLayout.NORTH);
        card.add(textPanel,  BorderLayout.CENTER);

        return card;
    }

    public void loadStats() {
        lblCommandes.setText(String.valueOf(commandeDAO.getNbCommandesAujourdhui()));
        lblCa.setText(String.format("%.2f €", commandeDAO.getCaTotal()));
        lblClients.setText(String.valueOf(commandeDAO.getNbClients()));
    }
}
