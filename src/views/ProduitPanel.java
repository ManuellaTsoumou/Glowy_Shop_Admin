package views;

import dao.ProduitDAO;
import models.Produit;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class ProduitPanel extends JPanel {

    private final ProduitDAO dao = new ProduitDAO();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField txtSearch;

    private JTextField txtNom, txtMarque, txtPrix, txtStock, txtImage, txtCategorieId;
    private JTextArea  txtDescription;
    private JCheckBox  chkVegan;
    private JLabel     formTitre;
    private int        editingId = -1;

    public ProduitPanel() {
        setBackground(MainFrame.GRIS_DOUX);
        setLayout(new BorderLayout());
        build();
        loadProduits();
    }

    private void build() {
        // ── En-tête ──────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(25, 25, 15, 25));

        JLabel titre = new JLabel("Gestion des produits 📦");
        titre.setFont(new Font("Georgia", Font.BOLD, 24));
        titre.setForeground(MainFrame.GRIS_SOMBRE);

        // Barre de recherche
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchRow.setOpaque(false);
        txtSearch = new JTextField(18);
        txtSearch.setFont(MainFrame.FONT_CORPS);
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(6, 10, 6, 10)));
        txtSearch.setToolTipText("Rechercher par nom ou marque…");

        JButton btnSearch = DashboardPanel.btnSecondary("Rechercher");
        btnSearch.setPreferredSize(new Dimension(110, 34));
        btnSearch.addActionListener(e -> filtrer());
        txtSearch.addActionListener(e -> filtrer());

        searchRow.add(new JLabel("Recherche : "));
        searchRow.add(txtSearch);
        searchRow.add(btnSearch);

        header.add(titre,     BorderLayout.WEST);
        header.add(searchRow, BorderLayout.EAST);

        // ── Corps ────────────────────────────────────────────
        JPanel body = new JPanel(new BorderLayout(15, 0));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(0, 25, 25, 25));
        body.add(buildForm(),  BorderLayout.WEST);
        body.add(buildTable(), BorderLayout.CENTER);

        add(header, BorderLayout.NORTH);
        add(body,   BorderLayout.CENTER);
    }

    // ── FORMULAIRE ───────────────────────────────────────────
    private JPanel buildForm() {
        JPanel wrap = DashboardPanel.card();
        wrap.setLayout(new BorderLayout());
        wrap.setPreferredSize(new Dimension(330, 0));

        formTitre = new JLabel("➕  Ajouter un produit");
        formTitre.setFont(new Font("Georgia", Font.BOLD, 16));
        formTitre.setForeground(MainFrame.ROSE_PROFOND);
        formTitre.setBorder(new EmptyBorder(0, 0, 14, 0));

        JPanel fields = new JPanel();
        fields.setOpaque(false);
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));

        txtNom         = addField(fields, "Nom *");
        txtMarque      = addField(fields, "Marque *");
        txtPrix        = addField(fields, "Prix (€) *");
        txtStock       = addField(fields, "Stock");
        txtCategorieId = addField(fields, "ID Catégorie");
        txtImage       = addField(fields, "URL Image");

        addLabel(fields, "Description");
        txtDescription = new JTextArea(3, 20);
        txtDescription.setFont(MainFrame.FONT_CORPS);
        txtDescription.setLineWrap(true);
        txtDescription.setBorder(new CompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(6, 8, 6, 8)));
        JScrollPane ds = new JScrollPane(txtDescription);
        ds.setBorder(null);
        ds.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        ds.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(ds);
        fields.add(Box.createVerticalStrut(10));

        chkVegan = new JCheckBox("🌿  Produit Vegan");
        chkVegan.setFont(MainFrame.FONT_CORPS);
        chkVegan.setOpaque(false);
        chkVegan.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(chkVegan);
        fields.add(Box.createVerticalStrut(16));

        // Boutons — même style que .btn du site
        JButton btnSave   = DashboardPanel.btnPrimary("✅  Enregistrer");
        JButton btnDel    = DashboardPanel.btnDanger("🗑  Supprimer");
        JButton btnToggle = DashboardPanel.btnWarning("⏸  Activer / Désactiver");
        JButton btnReset  = DashboardPanel.btnSecondary("✕  Vider le formulaire");

        for (JButton b : new JButton[]{btnSave, btnDel, btnToggle, btnReset}) {
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            b.setAlignmentX(LEFT_ALIGNMENT);
        }

        fields.add(btnSave);   fields.add(Box.createVerticalStrut(6));
        fields.add(btnDel);    fields.add(Box.createVerticalStrut(6));
        fields.add(btnToggle); fields.add(Box.createVerticalStrut(6));
        fields.add(btnReset);

        btnSave.addActionListener(e   -> sauvegarder());
        btnDel.addActionListener(e    -> supprimer());
        btnToggle.addActionListener(e -> toggle());
        btnReset.addActionListener(e  -> resetForm());

        JScrollPane sf = new JScrollPane(fields);
        sf.setBorder(null);
        sf.setOpaque(false);
        sf.getViewport().setOpaque(false);

        wrap.add(formTitre, BorderLayout.NORTH);
        wrap.add(sf,        BorderLayout.CENTER);
        return wrap;
    }

    // ── TABLEAU ──────────────────────────────────────────────
    private JPanel buildTable() {
        String[] cols = {"ID", "Nom", "Marque", "Prix", "Stock", "Vegan", "Statut"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(36);
        table.setFont(MainFrame.FONT_CORPS);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(MainFrame.ROSE_PALE);
        table.setSelectionForeground(MainFrame.ROSE_PROFOND);

        // Header — comme thead du site (rose-pale bg, rose-profond text)
        JTableHeader th = table.getTableHeader();
        th.setFont(new Font("Segoe UI", Font.BOLD, 11));
        th.setBackground(MainFrame.ROSE_PALE);
        th.setForeground(MainFrame.ROSE_PROFOND);
        th.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, MainFrame.ROSE_MEDIUM));
        th.setReorderingAllowed(false);

        // Largeurs
        table.getColumnModel().getColumn(0).setMaxWidth(45);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(75);
        table.getColumnModel().getColumn(4).setPreferredWidth(55);
        table.getColumnModel().getColumn(5).setPreferredWidth(70);
        table.getColumnModel().getColumn(6).setPreferredWidth(75);

        // Renderer lignes alternées
        DefaultTableCellRenderer rowR = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!sel) l.setBackground(row % 2 == 0 ? MainFrame.BLANC : MainFrame.GRIS_DOUX);
                return l;
            }
        };

        // Renderer badges (vegan + statut) — comme .badge du site
        DefaultTableCellRenderer badgeR = new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                String val = v == null ? "" : v.toString();
                JLabel l = new JLabel(val, SwingConstants.CENTER);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setOpaque(true);
                if (val.contains("Actif") || val.contains("Vegan")) {
                    l.setBackground(new Color(232, 245, 233));
                    l.setForeground(MainFrame.SUCCES);
                } else {
                    l.setBackground(new Color(255, 235, 238));
                    l.setForeground(MainFrame.ERREUR);
                }
                l.setBorder(new EmptyBorder(0, 8, 0, 8));
                return l;
            }
        };

        for (int i = 0; i < cols.length; i++)
            table.getColumnModel().getColumn(i).setCellRenderer(
                (i == 5 || i == 6) ? badgeR : rowR);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0)
                remplirForm();
        });

        // Container carte blanche autour du tableau
        JPanel wrap = DashboardPanel.card();
        wrap.setLayout(new BorderLayout());
        wrap.setBorder(new EmptyBorder(0, 0, 0, 0));
        wrap.setOpaque(true);
        wrap.setBackground(MainFrame.BLANC);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(MainFrame.BLANC);
        wrap.add(th,     BorderLayout.NORTH);
        wrap.add(scroll, BorderLayout.CENTER);
        return wrap;
    }

    // ── Helpers formulaire ───────────────────────────────────
    private void addLabel(JPanel p, String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(MainFrame.GRIS_SOMBRE);
        l.setAlignmentX(LEFT_ALIGNMENT);
        l.setBorder(new EmptyBorder(4, 0, 3, 0));
        p.add(l);
    }

    private JTextField addField(JPanel p, String label) {
        addLabel(p, label);
        JTextField tf = new JTextField();
        tf.setFont(MainFrame.FONT_CORPS);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(6, 10, 6, 10)));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tf.setAlignmentX(LEFT_ALIGNMENT);
        p.add(tf);
        p.add(Box.createVerticalStrut(6));
        return tf;
    }

    // ── Actions ──────────────────────────────────────────────
    public void loadProduits() {
        tableModel.setRowCount(0);
        for (Produit p : dao.getAllProduits())
            tableModel.addRow(row(p));
    }

    private void filtrer() {
        String q = txtSearch.getText().trim().toLowerCase();
        tableModel.setRowCount(0);
        for (Produit p : dao.getAllProduits())
            if (q.isEmpty() || p.getNom().toLowerCase().contains(q)
                || p.getMarque().toLowerCase().contains(q))
                tableModel.addRow(row(p));
    }

    private Object[] row(Produit p) {
        return new Object[]{
            p.getId(), p.getNom(), p.getMarque(),
            String.format("%.2f €", p.getPrix()), p.getStock(),
            p.isVegan()  ? "✅ Vegan"  : "❌ Non",
            p.isActive() ? "✅ Actif"  : "⏸ Inactif"
        };
    }

    private void remplirForm() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        int id = (int) tableModel.getValueAt(row, 0);
        Produit p = dao.getProduitById(id);
        if (p == null) return;
        editingId = id;
        formTitre.setText("✏️  Modifier le produit");
        txtNom.setText(p.getNom());
        txtMarque.setText(p.getMarque());
        txtPrix.setText(String.valueOf(p.getPrix()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtImage.setText(p.getImageUrl());
        txtCategorieId.setText(String.valueOf(p.getCategorieId()));
        txtDescription.setText(p.getDescription());
        chkVegan.setSelected(p.isVegan());
    }

    private void sauvegarder() {
        if (txtNom.getText().isEmpty() || txtPrix.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom et prix obligatoires.", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Produit p = new Produit();
        p.setNom(txtNom.getText().trim());
        p.setMarque(txtMarque.getText().trim());
        try { p.setPrix(Double.parseDouble(txtPrix.getText().trim())); }
        catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Prix invalide.", "Erreur", JOptionPane.ERROR_MESSAGE); return;
        }
        p.setStock(txtStock.getText().isEmpty() ? 0 : Integer.parseInt(txtStock.getText().trim()));
        p.setImageUrl(txtImage.getText().trim());
        p.setCategorieId(txtCategorieId.getText().isEmpty() ? 1 : Integer.parseInt(txtCategorieId.getText().trim()));
        p.setDescription(txtDescription.getText().trim());
        p.setVegan(chkVegan.isSelected());

        boolean ok;
        if (editingId > 0) { p.setId(editingId); ok = dao.updateProduit(p); }
        else                ok = dao.addProduit(p);

        if (ok) { JOptionPane.showMessageDialog(this, "✅ Enregistré avec succès !"); loadProduits(); resetForm(); }
        else      JOptionPane.showMessageDialog(this, "❌ Erreur lors de l'enregistrement.", "Erreur", JOptionPane.ERROR_MESSAGE);
    }

    private void supprimer() {
        if (editingId < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un produit."); return; }
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce produit définitivement ?",
            "Confirmation", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (dao.deleteProduit(editingId)) { JOptionPane.showMessageDialog(this, "✅ Supprimé !"); loadProduits(); resetForm(); }
            else JOptionPane.showMessageDialog(this, "❌ Impossible (commandes liées).", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggle() {
        if (editingId < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez un produit."); return; }
        if (dao.toggleActif(editingId)) { JOptionPane.showMessageDialog(this, "✅ Statut mis à jour !"); loadProduits(); }
    }

    private void resetForm() {
        editingId = -1;
        formTitre.setText("➕  Ajouter un produit");
        txtNom.setText(""); txtMarque.setText(""); txtPrix.setText("");
        txtStock.setText(""); txtImage.setText(""); txtCategorieId.setText("");
        txtDescription.setText(""); chkVegan.setSelected(false);
        table.clearSelection();
    }
}
