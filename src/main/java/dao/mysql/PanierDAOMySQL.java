package dao.mysql;

import dao.PanierDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import metier.model.Client;
import metier.model.Panier;
import metier.model.Produit;

public class PanierDAOMySQL implements PanierDAO {

    @Override
    public Panier ajouter(Panier panier) {
        String insertPanier = "INSERT INTO paniers (client_id) VALUES (?)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(insertPanier, Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, panier.getClient().getId());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        panier.setId(keys.getLong(1));
                    }
                }
                saveLignes(conn, panier);
                conn.commit();
                return panier;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la création du panier", e);
        }
    }

    @Override
    public Optional<Panier> trouverParId(Long id) {
        String sql = """
                SELECT p.id AS panier_id,
                       c.id AS c_id, c.nom AS c_nom, c.email AS c_email, c.telephone AS c_telephone
                FROM paniers p
                JOIN clients c ON c.id = p.client_id
                WHERE p.id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Client client = ClientDAOMySQL.mapRowWithPrefix(rs, "c_");
                    Panier panier = new Panier(rs.getLong("panier_id"), client);
                    loadLignes(conn, panier);
                    return Optional.of(panier);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement du panier #" + id, e);
        }
    }

    @Override
    public Optional<Panier> trouverParClient(Long clientId) {
        String sql = """
                SELECT p.id AS panier_id,
                       c.id AS c_id, c.nom AS c_nom, c.email AS c_email, c.telephone AS c_telephone
                FROM paniers p
                JOIN clients c ON c.id = p.client_id
                WHERE p.client_id = ?
                """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Client client = ClientDAOMySQL.mapRowWithPrefix(rs, "c_");
                    Panier panier = new Panier(rs.getLong("panier_id"), client);
                    loadLignes(conn, panier);
                    return Optional.of(panier);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement du panier du client #" + clientId, e);
        }
    }

    @Override
    public List<Panier> lister() {
        String sql = """
                SELECT p.id AS panier_id,
                       c.id AS c_id, c.nom AS c_nom, c.email AS c_email, c.telephone AS c_telephone
                FROM paniers p
                JOIN clients c ON c.id = p.client_id
                ORDER BY p.id ASC
                """;
        List<Panier> paniers = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client client = ClientDAOMySQL.mapRowWithPrefix(rs, "c_");
                Panier panier = new Panier(rs.getLong("panier_id"), client);
                loadLignes(conn, panier);
                paniers.add(panier);
            }
            return paniers;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement des paniers", e);
        }
    }

    @Override
    public void mettreAJour(Panier panier) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM lignes_panier WHERE panier_id = ?")) {
                    del.setLong(1, panier.getId());
                    del.executeUpdate();
                }
                saveLignes(conn, panier);
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la mise à jour du panier", e);
        }
    }

    @Override
    public void supprimer(Long id) {
        String sql = "DELETE FROM paniers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la suppression du panier", e);
        }
    }

    private void saveLignes(Connection conn, Panier panier) throws SQLException {
        if (panier.estVide()) {
            return;
        }
        String insertLigne = "INSERT INTO lignes_panier (panier_id, produit_id, quantite) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insertLigne)) {
            for (Panier.LignePanier ligne : panier.getLignes().values()) {
                ps.setLong(1, panier.getId());
                ps.setLong(2, ligne.getProduit().getId());
                ps.setInt(3, ligne.getQuantite());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void loadLignes(Connection conn, Panier panier) throws SQLException {
        String sql = """
                SELECT lp.quantite,
                       pr.id AS pr_id, pr.nom AS pr_nom, pr.categorie AS pr_categorie,
                       pr.prix_base AS pr_prix_base, pr.stock AS pr_stock,
                       pr.type_produit AS pr_type_produit, pr.taux_remise AS pr_taux_remise
                FROM lignes_panier lp
                JOIN produits pr ON pr.id = lp.produit_id
                WHERE lp.panier_id = ?
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, panier.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produit produit = ProduitDAOMySQL.mapRowWithPrefix(rs, "pr_");
                    int quantite = rs.getInt("quantite");
                    panier.getLignes().put(produit, new Panier.LignePanier(produit, quantite));
                }
            }
        }
    }
}
