package views;

import dao.CommandeDAO;
import models.Commande;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class CommandePanel extends JPanel {

    private final CommandeDAO dao = new CommandeDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField   txtSearch;
    private JComboBox<String> comboStatut;
    private JLabel lblDetail;

    // Couleurs statuts — identiques aux badges CSS du site
    private static final java.util.Map<String, Color[]> COULEURS = new java.util.LinkedHashMap<>() {{
        put("en_attente", new Color[]{new Color(255, 248, 225), new Color(245, 127, 23)});
        put("confirmee",  new Color[]{new Color(227, 242, 253), new Color(21, 101, 192)});
        put("expediee",   new Color[]{new Color(243, 229, 245), new Color(106, 27, 154)});
        put("livree",     new Color[]{new Color(232, 245, 233), new Color(46, 125, 50)});
        put("annulee",    new Color[]{new Color(255, 235, 238), new Color(198, 40, 40)});
    }};

    public CommandePanel() {
        setBackground(MainFrame.GRIS_DOUX);
        setLayout(new BorderLayout());
        build();
        charger();
    }

    private void build() {
        // ── En-tête ──────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(25, 25, 15, 25));

        JLabel titre = new JLabel("Gestion des commandes 🛒");
        titre.setFont(new Font("Georgia", Font.BOLD, 24));
        titre.setForeground(MainFrame.GRIS_SOMBRE);

        // Filtres
        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtres.setOpaque(false);

        txtSearch = new JTextField(15);
        txtSearch.setFont(MainFrame.FONT_CORPS);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(6, 10, 6, 10)));
        txtSearch.setToolTipText("Client ou #ID…");

        comboStatut = new JComboBox<>(
            new String[]{"Tous","en_attente","confirmee","expediee","livree","annulee"});
        comboStatut.setFont(MainFrame.FONT_CORPS);
        comboStatut.setPreferredSize(new Dimension(145, 34));

        JButton btnFilt = DashboardPanel.btnPrimary("Filtrer");
        JButton btnReset = DashboardPanel.btnSecondary("🔄 Reset");
        btnFilt.setPreferredSize(new Dimension(90, 34));
        btnReset.setPreferredSize(new Dimension(90, 34));

        btnFilt.addActionListener(e -> charger());
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            comboStatut.setSelectedIndex(0);
            charger();
        });
        txtSearch.addActionListener(e -> charger());

        filtres.add(new JLabel("Client / ID :"));
        filtres.add(txtSearch);
        filtres.add(new JLabel("Statut :"));
        filtres.add(comboStatut);
        filtres.add(btnFilt);
        filtres.add(btnReset);

        header.add(titre,   BorderLayout.WEST);
        header.add(filtres, BorderLayout.EAST);

        // ── Corps ────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 25, 25, 25));
        body.add(buildTable(),  BorderLayout.CENTER);
        body.add(buildFooter(), BorderLayout.SOUTH);

        add(header, BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);
    }

    // ── TABLEAU ──────────────────────────────────────────────
    private JPanel buildTable() {
        String[] cols = {"#", "Client", "Statut", "Total TTC", "Adresse", "Date"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setRowHeight(38);
        table.setFont(MainFrame.FONT_CORPS);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(MainFrame.ROSE_PALE);
        table.setSelectionForeground(MainFrame.ROSE_PROFOND);

        // Header — rose-pale / rose-profond comme le CSS
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 11));
        th.setBackground(MainFrame.ROSE_PALE);
        th.setForeground(MainFrame.ROSE_PROFOND);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.ROSE_MEDIUM));
        th.setReorderingAllowed(false);

        // Largeurs colonnes
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(110);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(5).setPreferredWidth(105);

        // Renderer lignes alternées
        DefaultTableCellRenderer rowR = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!sel) l.setBackground(row % 2 == 0 ? MainFrame.BLANC : MainFrame.GRIS_DOUX);
                return l;
            }
        };

        // Renderer badge statut coloré
        DefaultTableCellRenderer badgeR = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String val = v == null ? "" : v.toString();
                Color[] c = COULEURS.getOrDefault(val,
                    new Color[]{new Color(245,245,245), new Color(97,97,97)});

                JPanel cell = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
                cell.setBackground(row % 2 == 0 ? MainFrame.BLANC : MainFrame.GRIS_DOUX);
                if (sel) cell.setBackground(MainFrame.ROSE_PALE);

                JLabel badge = new JLabel(val, SwingConstants.CENTER);
                badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
                badge.setForeground(c[1]);
                badge.setBackground(c[0]);
                badge.setOpaque(true);
                badge.setBorder(new EmptyBorder(3, 10, 3, 10));
                cell.add(badge);
                return cell;
            }
        };

        for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(i == 2 ? badgeR : rowR);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                afficherDetail();
        });

        // Enveloppe carte blanche
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(MainFrame.BLANC);
        wrap.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(MainFrame.ROSE_PALE, 2),
            null));

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(MainFrame.BLANC);

        wrap.add(th,     BorderLayout.NORTH);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    // ── PIED : détail + boutons d'action ─────────────────────
    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout(10, 0));
        footer.setOpaque(false);

        lblDetail = new JLabel("Sélectionnez une commande pour voir les actions disponibles.");
        lblDetail.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblDetail.setForeground(new Color(136, 136, 136));

        // Boutons d'action — même hiérarchie de couleurs que le CSS
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.setOpaque(false);

        JButton btnOK   = DashboardPanel.btnPrimary("✅ Confirmer");
        JButton btnShip = makeBtn("📦 Expédier",  new Color(81,  45, 168));
        JButton btnDone = makeBtn("🏠 Livrer",    new Color(27,  94,  32));
        JButton btnCanc = DashboardPanel.btnDanger("❌ Annuler");
        JButton btnDel  = makeBtn("🗑 Supprimer", new Color(97,  97,  97));

        btnOK.addActionListener(e   -> changerStatut("confirmee"));
        btnShip.addActionListener(e -> changerStatut("expediee"));
        btnDone.addActionListener(e -> changerStatut("livree"));
        btnCanc.addActionListener(e -> changerStatut("annulee"));
        btnDel.addActionListener(e  -> supprimerCommande());

        actions.add(btnOK);
        actions.add(btnShip);
        actions.add(btnDone);
        actions.add(btnCanc);
        actions.add(btnDel);

        footer.add(lblDetail, BorderLayout.WEST);
        footer.add(actions,   BorderLayout.EAST);
        return footer;
    }

    private JButton makeBtn(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(MainFrame.BLANC);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(9, 14, 9, 14));
        return b;
    }

    // ── Actions ──────────────────────────────────────────────
    private void charger() {
        tableModel.setRowCount(0);
        String search = txtSearch.getText().trim();
        String statut = (String) comboStatut.getSelectedItem();
        for (Commande c : dao.getAllCommandes(search, statut)) {
            tableModel.addRow(new Object[]{
                "#" + c.getId(),
                c.getClientNom(),
                c.getStatut(),
                String.format("%.2f €", c.getTotalTtc()),
                c.getAdresseLivraisonResume(),
                c.getDateCommandeFormatee()
            });
        }
    }

    private void afficherDetail() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        lblDetail.setText(
            "  Commande " + tableModel.getValueAt(row, 0)
            + "  —  " + tableModel.getValueAt(row, 1)
            + "  —  " + tableModel.getValueAt(row, 2)
            + "  —  " + tableModel.getValueAt(row, 3)
        );
        lblDetail.setForeground(MainFrame.GRIS_SOMBRE);
    }

    private Integer getSelectedId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner une commande.");
            return null;
        }
        return Integer.parseInt(tableModel.getValueAt(row, 0).toString().replace("#", ""));
    }

    private void changerStatut(String statut) {
        Integer id = getSelectedId();
        if (id == null) return;
        if (dao.updateStatutCommande(id, statut)) {
            JOptionPane.showMessageDialog(this, "✅ Statut mis à jour !");
            charger();
        }
    }

    private void supprimerCommande() {
        Integer id = getSelectedId();
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this,
            "Supprimer définitivement cette commande ?",
            "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (dao.deleteCommande(id)) {
                JOptionPane.showMessageDialog(this, "✅ Commande supprimée !");
                charger();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Suppression impossible.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
