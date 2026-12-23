package dao.mysql;

import dao.CommandeDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import metier.model.Client;
import metier.model.Commande;
import metier.model.Produit;

public class CommandeDAOMySQL implements CommandeDAO {

    private static final String SELECT_COMMANDE_BASE = """
            SELECT cmd.id AS cmd_id, cmd.date_creation AS cmd_date, cmd.statut AS cmd_statut,
                   c.id AS c_id, c.nom AS c_nom, c.email AS c_email, c.telephone AS c_telephone
            FROM commandes cmd
            JOIN clients c ON c.id = cmd.client_id
            """;

    @Override
    public Commande ajouter(Commande commande) {
        String insertCmd = "INSERT INTO commandes (client_id, date_creation, statut) VALUES (?, ?, ?)";
        String insertLigne = """
                INSERT INTO lignes_commande (commande_id, produit_id, quantite, prix_unitaire)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(insertCmd, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setLong(1, commande.getClient().getId());
                    ps.setTimestamp(2, Timestamp.valueOf(commande.getDateCreation()));
                    ps.setString(3, commande.getStatut().name());
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            commande.setId(keys.getLong(1));
                        }
                    }
                }
                try (PreparedStatement psLigne = conn.prepareStatement(insertLigne)) {
                    for (Commande.LigneCommande ligne : commande.getLignes()) {
                        psLigne.setLong(1, commande.getId());
                        psLigne.setLong(2, ligne.getProduit().getId());
                        psLigne.setInt(3, ligne.getQuantite());
                        psLigne.setDouble(4, ligne.getPrixUnitaire());
                        psLigne.addBatch();
                    }
                    psLigne.executeBatch();
                }
                conn.commit();
                return commande;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de l'enregistrement de la commande", e);
        }
    }

    @Override
    public Optional<Commande> trouverParId(Long id) {
        String sql = SELECT_COMMANDE_BASE + " WHERE cmd.id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Commande cmd = mapCommande(rs);
                    loadLignes(conn, cmd);
                    return Optional.of(cmd);
                }
            }
            return Optional.empty();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement de la commande #" + id, e);
        }
    }

    @Override
    public List<Commande> lister() {
        String sql = SELECT_COMMANDE_BASE + " ORDER BY cmd.date_creation DESC, cmd.id DESC";
        List<Commande> commandes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Commande cmd = mapCommande(rs);
                loadLignes(conn, cmd);
                commandes.add(cmd);
            }
            return commandes;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement des commandes", e);
        }
    }

    @Override
    public List<Commande> trouverParClient(Long clientId) {
        String sql = SELECT_COMMANDE_BASE + " WHERE cmd.client_id = ? ORDER BY cmd.date_creation DESC, cmd.id DESC";
        List<Commande> commandes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande cmd = mapCommande(rs);
                    loadLignes(conn, cmd);
                    commandes.add(cmd);
                }
            }
            return commandes;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement des commandes du client #" + clientId, e);
        }
    }

    @Override
    public List<Commande> trouverParStatut(Commande.Statut statut) {
        String sql = SELECT_COMMANDE_BASE + " WHERE cmd.statut = ? ORDER BY cmd.date_creation DESC, cmd.id DESC";
        List<Commande> commandes = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande cmd = mapCommande(rs);
                    loadLignes(conn, cmd);
                    commandes.add(cmd);
                }
            }
            return commandes;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du filtrage des commandes par statut", e);
        }
    }

    @Override
    public void mettreAJour(Commande commande) {
        String sql = "UPDATE commandes SET statut = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, commande.getStatut().name());
            ps.setLong(2, commande.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la mise à jour de la commande", e);
        }
    }

    @Override
    public void supprimer(Long id) {
        String sql = "DELETE FROM commandes WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la suppression de la commande", e);
        }
    }

    private Commande mapCommande(ResultSet rs) throws SQLException {
        Client client = ClientDAOMySQL.mapRowWithPrefix(rs, "c_");
        Commande cmd = new Commande(rs.getLong("cmd_id"), client);
        Timestamp ts = rs.getTimestamp("cmd_date");
        if (ts != null) {
            cmd.setDateCreation(ts.toLocalDateTime());
        }
        cmd.setStatut(Commande.Statut.valueOf(rs.getString("cmd_statut")));
        return cmd;
    }

    private void loadLignes(Connection conn, Commande commande) throws SQLException {
        String sql = """
                SELECT lc.quantite, lc.prix_unitaire,
                       pr.id AS pr_id, pr.nom AS pr_nom, pr.categorie AS pr_categorie,
                       pr.prix_base AS pr_prix_base, pr.stock AS pr_stock,
                       pr.type_produit AS pr_type_produit, pr.taux_remise AS pr_taux_remise
                FROM lignes_commande lc
                JOIN produits pr ON pr.id = lc.produit_id
                WHERE lc.commande_id = ?
                ORDER BY lc.id ASC
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, commande.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Produit produit = ProduitDAOMySQL.mapRowWithPrefix(rs, "pr_");
                    commande.ajouterLigne(produit, rs.getInt("quantite"), rs.getDouble("prix_unitaire"));
                }
            }
        }
    }
}
