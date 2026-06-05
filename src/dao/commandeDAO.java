package dao;

import config.DatabaseConnection;
import models.Commande;

import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CommandeDAO {

    // Récupérer toutes les commandes avec filtres optionnels
    public List<Commande> getAllCommandes(String recherche, String statut) {
        List<Commande> commandes = new ArrayList<>();

        StringBuilder sql = new StringBuilder(
            "SELECT o.*, u.prenom, u.nom FROM orders o " +
            "JOIN users u ON o.user_id = u.id WHERE 1=1"
        );

        if (recherche != null && !recherche.isEmpty()) {
            sql.append(" AND (u.prenom LIKE ? OR u.nom LIKE ? OR CAST(o.id AS CHAR) LIKE ?)");
        }
        if (statut != null && !statut.equals("Tous")) {
            sql.append(" AND o.statut = ?");
        }
        sql.append(" ORDER BY o.created_at DESC");

        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (recherche != null && !recherche.isEmpty()) {
                String like = "%" + recherche + "%";
                stmt.setString(idx++, like);
                stmt.setString(idx++, like);
                stmt.setString(idx++, like);
            }
            if (statut != null && !statut.equals("Tous")) {
                stmt.setString(idx, statut);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                commandes.add(mapCommande(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllCommandes : " + e.getMessage());
        }
        return commandes;
    }

    // Surcharge sans filtre (compatibilité)
    public List<Commande> getAllCommandes() {
        return getAllCommandes(null, null);
    }

    // Modifier le statut d'une commande
    public boolean updateStatutCommande(int id, String statut) {
        String sql = "UPDATE orders SET statut = ? WHERE id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, statut);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateStatutCommande : " + e.getMessage());
        }
        return false;
    }

    // Supprimer une commande (et ses items)
    public boolean deleteCommande(int id) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            // Supprimer les items liés d'abord (contrainte FK)
            try (PreparedStatement s1 = conn.prepareStatement("DELETE FROM order_items WHERE order_id = ?")) {
                s1.setInt(1, id);
                s1.executeUpdate();
            }
            try (PreparedStatement s2 = conn.prepareStatement("DELETE FROM orders WHERE id = ?")) {
                s2.setInt(1, id);
                return s2.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println("Erreur deleteCommande : " + e.getMessage());
        }
        return false;
    }

    // Stats dashboard
    public int getNbCommandesAujourdhui() {
        String sql = "SELECT COUNT(*) FROM orders WHERE DATE(created_at) = CURDATE()";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNbCommandesAujourdhui : " + e.getMessage());
        }
        return 0;
    }

    public double getCaTotal() {
        String sql = "SELECT COALESCE(SUM(total_ttc), 0) FROM orders WHERE statut != 'annulee'";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println("Erreur getCaTotal : " + e.getMessage());
        }
        return 0;
    }

    public int getNbClients() {
        String sql = "SELECT COUNT(*) FROM users WHERE role = 'client'";
        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Erreur getNbClients : " + e.getMessage());
        }
        return 0;
    }

    // Commandes par jour sur les N derniers jours (pour le graphique)
    public Map<String, Integer> getCommandesParJour(int nbJours) {
        Map<String, Integer> data = new LinkedHashMap<>();
        String sql = "SELECT DATE(created_at) as jour, COUNT(*) as nb " +
                     "FROM orders " +
                     "WHERE created_at >= DATE_SUB(CURDATE(), INTERVAL ? DAY) " +
                     "GROUP BY DATE(created_at) ORDER BY jour ASC";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, nbJours);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                data.put(rs.getString("jour"), rs.getInt("nb"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getCommandesParJour : " + e.getMessage());
        }
        return data;
    }

    private Commande mapCommande(ResultSet rs) throws SQLException {
        return new Commande(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("statut"),
            rs.getDouble("total_ttc"),
            rs.getString("adresse_livraison"),
            rs.getString("created_at"),
            rs.getString("prenom"),
            rs.getString("nom")
        );
    }
}
