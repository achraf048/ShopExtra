package dao.mysql;

import dao.ProduitDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import metier.model.Produit;
import metier.model.ProduitPremium;
import metier.model.ProduitStandard;

public class ProduitDAOMySQL implements ProduitDAO {

    @Override
    public Produit ajouter(Produit produit) {
        String sql = """
                INSERT INTO produits (nom, categorie, prix_base, stock, type_produit, taux_remise)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            fillStatement(ps, produit);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    produit.setId(keys.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de l'ajout du produit", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(Long id) {
        String sql = "SELECT id, nom, categorie, prix_base, stock, type_produit, taux_remise FROM produits WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la recherche du produit #" + id, e);
        }
    }

    @Override
    public List<Produit> lister() {
        String sql = "SELECT id, nom, categorie, prix_base, stock, type_produit, taux_remise FROM produits ORDER BY id ASC";
        List<Produit> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement des produits", e);
        }
    }

    @Override
    public void mettreAJour(Produit produit) {
        String sql = """
                UPDATE produits
                SET nom = ?, categorie = ?, prix_base = ?, stock = ?, type_produit = ?, taux_remise = ?
                WHERE id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, produit);
            ps.setLong(7, produit.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la mise à jour du produit", e);
        }
    }

    @Override
    public void supprimer(Long id) {
        String sql = "DELETE FROM produits WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la suppression du produit", e);
        }
    }

    @Override
    public List<Produit> trouverParCategorie(String categorie) {
        String sql = """
                SELECT id, nom, categorie, prix_base, stock, type_produit, taux_remise
                FROM produits
                WHERE LOWER(categorie) = LOWER(?)
                ORDER BY id ASC
                """;
        List<Produit> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categorie);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la recherche par catégorie", e);
        }
    }

    @Override
    public List<Produit> trouverParNom(String nom) {
        String sql = """
                SELECT id, nom, categorie, prix_base, stock, type_produit, taux_remise
                FROM produits
                WHERE LOWER(nom) LIKE LOWER(?)
                ORDER BY id ASC
                """;
        List<Produit> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nom + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
            return result;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la recherche par nom", e);
        }
    }

    @Override
    public void mettreAJourStock(Long id, int nouveauStock) {
        String sql = "UPDATE produits SET stock = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nouveauStock);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la mise à jour du stock", e);
        }
    }

    private void fillStatement(PreparedStatement ps, Produit produit) throws SQLException {
        ps.setString(1, produit.getNom());
        ps.setString(2, produit.getCategorie());
        ps.setDouble(3, produit.getPrixBase());
        ps.setInt(4, produit.getStock());
        if (produit instanceof ProduitPremium premium) {
            ps.setString(5, "PREMIUM");
            ps.setDouble(6, premium.getTauxRemise());
        } else {
            ps.setString(5, "STANDARD");
            ps.setDouble(6, 0.0);
        }
    }

    static Produit mapRow(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String nom = rs.getString("nom");
        String categorie = rs.getString("categorie");
        double prixBase = rs.getDouble("prix_base");
        int stock = rs.getInt("stock");
        String type = rs.getString("type_produit");
        double tauxRemise = rs.getDouble("taux_remise");

        if ("PREMIUM".equalsIgnoreCase(type)) {
            return new ProduitPremium(id, nom, categorie, prixBase, stock, tauxRemise);
        }
        return new ProduitStandard(id, nom, categorie, prixBase, stock);
    }

    static Produit mapRowWithPrefix(ResultSet rs, String prefix) throws SQLException {
        Long id = rs.getLong(prefix + "id");
        String nom = rs.getString(prefix + "nom");
        String categorie = rs.getString(prefix + "categorie");
        double prixBase = rs.getDouble(prefix + "prix_base");
        int stock = rs.getInt(prefix + "stock");
        String type = rs.getString(prefix + "type_produit");
        double tauxRemise = rs.getDouble(prefix + "taux_remise");

        if ("PREMIUM".equalsIgnoreCase(type)) {
            return new ProduitPremium(id, nom, categorie, prixBase, stock, tauxRemise);
        }
        return new ProduitStandard(id, nom, categorie, prixBase, stock);
    }
}
