package dao;

import config.DatabaseConnection;
import models.Commande;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommandeDAO {

    // Récupérer toutes les commandes
    public List<Commande> getAllCommandes() {
        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT o.*, u.prenom, u.nom FROM orders o " +
                     "JOIN users u ON o.user_id = u.id " +
                     "ORDER BY o.created_at DESC";

        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                commandes.add(mapCommande(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllCommandes : " + e.getMessage());
        }
        return commandes;
    }

    // Modifier le statut d'une commande
    public boolean updateStatut(int id, String statut) {
        String sql = "UPDATE orders SET statut = ? WHERE id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, statut);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateStatut : " + e.getMessage());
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
            System.err.println("Erreur getNbCommandes : " + e.getMessage());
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

    // Mapper un ResultSet vers un objet Commande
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