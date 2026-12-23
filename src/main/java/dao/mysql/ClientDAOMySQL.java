package dao.mysql;

import dao.ClientDAO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import metier.model.Client;

public class ClientDAOMySQL implements ClientDAO {

    @Override
    public Client ajouter(Client client) {
        String sql = "INSERT INTO clients (nom, email, telephone) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getEmail());
            ps.setString(3, client.getTelephone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    client.setId(keys.getLong(1));
                }
            }
            return client;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de l'ajout du client", e);
        }
    }

    @Override
    public Optional<Client> trouverParId(Long id) {
        String sql = "SELECT id, nom, email, telephone FROM clients WHERE id = ?";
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
            throw DatabaseException.fromSql("Erreur lors de la recherche du client #" + id, e);
        }
    }

    @Override
    public List<Client> lister() {
        String sql = "SELECT id, nom, email, telephone FROM clients ORDER BY id ASC";
        List<Client> result = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors du chargement des clients", e);
        }
    }

    @Override
    public void mettreAJour(Client client) {
        String sql = "UPDATE clients SET nom = ?, email = ?, telephone = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, client.getNom());
            ps.setString(2, client.getEmail());
            ps.setString(3, client.getTelephone());
            ps.setLong(4, client.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la mise à jour du client", e);
        }
    }

    @Override
    public void supprimer(Long id) {
        String sql = "DELETE FROM clients WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de la suppression du client", e);
        }
    }

    static Client mapRow(ResultSet rs) throws SQLException {
        return new Client(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("email"),
                rs.getString("telephone")
        );
    }

    static Client mapRowWithPrefix(ResultSet rs, String prefix) throws SQLException {
        return new Client(
                rs.getLong(prefix + "id"),
                rs.getString(prefix + "nom"),
                rs.getString(prefix + "email"),
                rs.getString(prefix + "telephone")
        );
    }
}
