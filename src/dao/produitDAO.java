package dao;

import config.DatabaseConnection;
import models.Produit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {

    // Récupérer tous les produits
    public List<Produit> getAllProduits() {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY created_at DESC";

        try (Statement stmt = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                produits.add(mapProduit(rs));
            }
        } catch (SQLException e) {
            System.err.println("Erreur getAllProduits : " + e.getMessage());
        }
        return produits;
    }

    // Récupérer un produit par ID
    public Produit getProduitById(int id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return mapProduit(rs);
        } catch (SQLException e) {
            System.err.println("Erreur getProduitById : " + e.getMessage());
        }
        return null;
    }

    // Ajouter un produit
    public boolean addProduit(Produit p) {
        String sql = "INSERT INTO products (nom, description, prix, stock, marque, " +
                     "image_url, categorie_id, is_vegan, skin_types, concerns) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getDescription());
            stmt.setDouble(3, p.getPrix());
            stmt.setInt(4, p.getStock());
            stmt.setString(5, p.getMarque());
            stmt.setString(6, p.getImageUrl());
            stmt.setInt(7, p.getCategorieId());
            stmt.setBoolean(8, p.isVegan());
            stmt.setString(9, "[]");
            stmt.setString(10, "[]");
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur addProduit : " + e.getMessage());
        }
        return false;
    }

    // Modifier un produit
    public boolean updateProduit(Produit p) {
        String sql = "UPDATE products SET nom=?, description=?, prix=?, stock=?, " +
                     "marque=?, image_url=?, categorie_id=?, is_vegan=? WHERE id=?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setString(1, p.getNom());
            stmt.setString(2, p.getDescription());
            stmt.setDouble(3, p.getPrix());
            stmt.setInt(4, p.getStock());
            stmt.setString(5, p.getMarque());
            stmt.setString(6, p.getImageUrl());
            stmt.setInt(7, p.getCategorieId());
            stmt.setBoolean(8, p.isVegan());
            stmt.setInt(9, p.getId());
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur updateProduit : " + e.getMessage());
        }
        return false;
    }

    // Supprimer un produit
    public boolean deleteProduit(int id) {
        String sql = "DELETE FROM products WHERE id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur deleteProduit : " + e.getMessage());
        }
        return false;
    }

    // Activer / désactiver un produit
    public boolean toggleActif(int id) {
        String sql = "UPDATE products SET is_active = NOT is_active WHERE id = ?";
        try (PreparedStatement stmt = DatabaseConnection.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Erreur toggleActif : " + e.getMessage());
        }
        return false;
    }

    // Mapper un ResultSet vers un objet Produit
    private Produit mapProduit(ResultSet rs) throws SQLException {
        return new Produit(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getString("description"),
            rs.getDouble("prix"),
            rs.getInt("stock"),
            rs.getString("marque"),
            rs.getString("image_url"),
            rs.getDouble("note_moyenne"),
            rs.getInt("nb_avis"),
            rs.getBoolean("is_vegan"),
            rs.getBoolean("is_active"),
            rs.getInt("categorie_id")
        );
    }
}