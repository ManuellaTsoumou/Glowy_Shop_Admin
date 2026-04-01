package views;

import dao.ProduitDAO;
import models.Produit;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProduitPanel extends JPanel {

    private ProduitDAO produitDAO = new ProduitDAO();
    private DefaultTableModel tableModel;
    private JTable table;

    // Champs formulaire
    private JTextField txtNom, txtMarque, txtPrix, txtStock, txtImage, txtCategorieId;
    private JTextArea txtDescription;
    private JCheckBox chkVegan;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnToggle, btnVider;

    public ProduitPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        initComponents();
        loadProduits();
    }

    private void initComponents() {
        // Titre
        JLabel titre = new JLabel("📦 Gestion des produits");
        titre.setFont(new Font("Georgia", Font.BOLD, 24));
        titre.setForeground(new Color(194, 24, 91));
        titre.setBorder(new EmptyBorder(0, 0, 15, 0));
        add(titre, BorderLayout.NORTH);

        // Panel gauche — formulaire
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(252, 228, 236), 2),
            new EmptyBorder(15, 15, 15, 15)
        ));
        formPanel.setPreferredSize(new Dimension(320, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill      = GridBagConstraints.HORIZONTAL;
        gbc.insets    = new Insets(5, 5, 5, 5);
        gbc.gridwidth = GridBagConstraints.REMAINDER;

        JLabel formTitre = new JLabel("➕ Ajouter / Modifier");
        formTitre.setFont(new Font("Georgia", Font.BOLD, 16));
        formTitre.setForeground(new Color(194, 24, 91));
        formPanel.add(formTitre, gbc);

        txtNom         = addFormField(formPanel, gbc, "Nom *");
        txtMarque      = addFormField(formPanel, gbc, "Marque *");
        txtPrix        = addFormField(formPanel, gbc, "Prix (€) *");
        txtStock       = addFormField(formPanel, gbc, "Stock");
        txtImage       = addFormField(formPanel, gbc, "URL Image *");
        txtCategorieId = addFormField(formPanel, gbc, "ID Catégorie");

        // Description
        formPanel.add(new JLabel("Description *"), gbc);
        txtDescription = new JTextArea(3, 20);
        txtDescription.setLineWrap(true);
        txtDescription.setBorder(BorderFactory.createLineBorder(new Color(224, 224, 224), 2));
        formPanel.add(new JScrollPane(txtDescription), gbc);

        // Vegan
        chkVegan = new JCheckBox("🌿 Produit Vegan");
        chkVegan.setBackground(Color.WHITE);
        chkVegan.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(chkVegan, gbc);

        // Boutons
        btnAjouter   = createButton("➕ Ajouter",    new Color(194, 24, 91));
        btnModifier  = createButton("✏️ Modifier",   new Color(21, 101, 192));
        btnSupprimer = createButton("🗑️ Supprimer",  new Color(198, 40, 40));
        btnToggle    = createButton("⏸️ Activer/Désactiver", new Color(46, 125, 50));
        btnVider     = createButton("🔄 Vider",      new Color(100, 100, 100));

        formPanel.add(btnAjouter,   gbc);
        formPanel.add(btnModifier,  gbc);
        formPanel.add(btnSupprimer, gbc);
        formPanel.add(btnToggle,    gbc);
        formPanel.add(btnVider,     gbc);

        // Panel droit — tableau
        String[] colonnes = {"ID", "Nom", "Marque", "Prix", "Stock", "Vegan", "Actif"};
        tableModel = new DefaultTableModel(colonnes, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(30);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(252, 228, 236));
        table.getTableHeader().setForeground(new Color(194, 24, 91));
        table.setSelectionBackground(new Color(252, 228, 236));
        table.setSelectionForeground(new Color(194, 24, 91));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(252, 228, 236), 2));

        // Layout
        add(formPanel,  BorderLayout.WEST);
        add(scrollPane, BorderLayout.CENTER);

        // Actions
        btnAjouter.addActionListener(e -> ajouterProduit());
        btnModifier.addActionListener(e -> modifierProduit());
        btnSupprimer.addActionListener(e -> supprimerProduit());
        btnToggle.addActionListener(e -> toggleProduit());
        btnVider.addActionListener(e -> viderFormulaire());

        // Sélection dans le tableau
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                remplirFormulaire();
            }
        });
    }

    private JTextField addFormField(JPanel panel, GridBagConstraints gbc, String label) {
        panel.add(new JLabel(label), gbc);
        JTextField field = new JTextField();
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(224, 224, 224), 2),
            new EmptyBorder(5, 8, 5, 8)
        ));
        panel.add(field, gbc);
        return field;
    }

    private JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(280, 38));
        return btn;
    }

    public void loadProduits() {
        tableModel.setRowCount(0);
        List<Produit> produits = produitDAO.getAllProduits();
        for (Produit p : produits) {
            tableModel.addRow(new Object[]{
                p.getId(),
                p.getNom(),
                p.getMarque(),
                String.format("%.2f €", p.getPrix()),
                p.getStock(),
                p.isVegan() ? "✅" : "❌",
                p.isActive() ? "✅" : "❌"
            });
        }
    }

    private void remplirFormulaire() {
        int row = table.getSelectedRow();
        if (row == -1) return;
        int id = (int) tableModel.getValueAt(row, 0);
        Produit p = produitDAO.getProduitById(id);
        if (p == null) return;

        txtNom.setText(p.getNom());
        txtMarque.setText(p.getMarque());
        txtPrix.setText(String.valueOf(p.getPrix()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtImage.setText(p.getImageUrl());
        txtCategorieId.setText(String.valueOf(p.getCategorieId()));
        txtDescription.setText(p.getDescription());
        chkVegan.setSelected(p.isVegan());
    }

    private void ajouterProduit() {
        if (txtNom.getText().isEmpty() || txtPrix.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nom et prix sont obligatoires !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Produit p = new Produit();
        p.setNom(txtNom.getText());
        p.setMarque(txtMarque.getText());
        p.setPrix(Double.parseDouble(txtPrix.getText()));
        p.setStock(txtStock.getText().isEmpty() ? 0 : Integer.parseInt(txtStock.getText()));
        p.setImageUrl(txtImage.getText());
        p.setCategorieId(txtCategorieId.getText().isEmpty() ? 1 : Integer.parseInt(txtCategorieId.getText()));
        p.setDescription(txtDescription.getText());
        p.setVegan(chkVegan.isSelected());

        if (produitDAO.addProduit(p)) {
            JOptionPane.showMessageDialog(this, "✅ Produit ajouté !");
            loadProduits();
            viderFormulaire();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Erreur lors de l'ajout.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierProduit() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un produit à modifier !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Produit p = new Produit();
        p.setId((int) tableModel.getValueAt(row, 0));
        p.setNom(txtNom.getText());
        p.setMarque(txtMarque.getText());
        p.setPrix(Double.parseDouble(txtPrix.getText()));
        p.setStock(Integer.parseInt(txtStock.getText()));
        p.setImageUrl(txtImage.getText());
        p.setCategorieId(Integer.parseInt(txtCategorieId.getText()));
        p.setDescription(txtDescription.getText());
        p.setVegan(chkVegan.isSelected());

        if (produitDAO.updateProduit(p)) {
            JOptionPane.showMessageDialog(this, "✅ Produit modifié !");
            loadProduits();
            viderFormulaire();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Erreur lors de la modification.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerProduit() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un produit !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Supprimer ce produit ?", "Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(row, 0);
            if (produitDAO.deleteProduit(id)) {
                JOptionPane.showMessageDialog(this, "✅ Produit supprimé !");
                loadProduits();
                viderFormulaire();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Impossible de supprimer (commandes liées).", "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void toggleProduit() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un produit !", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        if (produitDAO.toggleActif(id)) {
            JOptionPane.showMessageDialog(this, "✅ Statut mis à jour !");
            loadProduits();
        }
    }

    private void viderFormulaire() {
        txtNom.setText("");
        txtMarque.setText("");
        txtPrix.setText("");
        txtStock.setText("");
        txtImage.setText("");
        txtCategorieId.setText("");
        txtDescription.setText("");
        chkVegan.setSelected(false);
        table.clearSelection();
    }
}