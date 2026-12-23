package dao.mysql;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DatabaseConnection {

    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/shopextra?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url;
    private static String user;
    private static String password;

    static {
        loadDefaults();
    }

    private DatabaseConnection() {
    }

    private static void loadDefaults() {
        Properties props = new Properties();
        try (InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
            }
        } catch (IOException ignored) {
            // Fall back to default values
        }

        url = envOrProp("SHOPEXTRA_DB_URL", props.getProperty("db.url", DEFAULT_URL));
        user = envOrProp("SHOPEXTRA_DB_USER", props.getProperty("db.user", DEFAULT_USER));
        password = envOrProp("SHOPEXTRA_DB_PASSWORD", props.getProperty("db.password", DEFAULT_PASSWORD));
    }

    private static String envOrProp(String envKey, String fallback) {
        String envVal = System.getenv(envKey);
        return (envVal != null && !envVal.isBlank()) ? envVal : fallback;
    }

    public static synchronized void configure(String newUrl, String newUser, String newPassword) {
        url = newUrl;
        user = newUser;
        password = newPassword != null ? newPassword : "";
    }

    public static synchronized String getUrl() {
        return url;
    }

    public static synchronized String getUser() {
        return user;
    }

    public static synchronized String getPassword() {
        return password;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static void testConnection() throws SQLException {
        try (Connection conn = getConnection()) {
            if (!conn.isValid(3)) {
                throw new SQLException("La connexion MySQL n'est pas valide.");
            }
        }
    }

    public static void initializeSchema() {
        String[] ddlStatements = {
                """
                CREATE TABLE IF NOT EXISTS produits (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(150) NOT NULL,
                    categorie VARCHAR(100) NOT NULL,
                    prix_base DOUBLE NOT NULL CHECK (prix_base >= 0),
                    stock INT NOT NULL CHECK (stock >= 0),
                    type_produit VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
                    taux_remise DOUBLE NOT NULL DEFAULT 0.0 CHECK (taux_remise >= 0 AND taux_remise <= 1)
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS clients (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    nom VARCHAR(150) NOT NULL,
                    email VARCHAR(150),
                    telephone VARCHAR(50)
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS paniers (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    client_id BIGINT NOT NULL UNIQUE,
                    CONSTRAINT fk_panier_client FOREIGN KEY (client_id)
                        REFERENCES clients(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS lignes_panier (
                    panier_id BIGINT NOT NULL,
                    produit_id BIGINT NOT NULL,
                    quantite INT NOT NULL CHECK (quantite > 0),
                    PRIMARY KEY (panier_id, produit_id),
                    CONSTRAINT fk_ligne_panier_panier FOREIGN KEY (panier_id)
                        REFERENCES paniers(id) ON DELETE CASCADE,
                    CONSTRAINT fk_ligne_panier_produit FOREIGN KEY (produit_id)
                        REFERENCES produits(id) ON DELETE CASCADE
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS commandes (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    client_id BIGINT NOT NULL,
                    date_creation DATETIME NOT NULL,
                    statut VARCHAR(20) NOT NULL,
                    CONSTRAINT fk_commande_client FOREIGN KEY (client_id)
                        REFERENCES clients(id) ON DELETE RESTRICT
                ) ENGINE=InnoDB
                """,
                """
                CREATE TABLE IF NOT EXISTS lignes_commande (
                    id BIGINT AUTO_INCREMENT PRIMARY KEY,
                    commande_id BIGINT NOT NULL,
                    produit_id BIGINT NOT NULL,
                    quantite INT NOT NULL CHECK (quantite > 0),
                    prix_unitaire DOUBLE NOT NULL CHECK (prix_unitaire >= 0),
                    CONSTRAINT fk_ligne_commande_commande FOREIGN KEY (commande_id)
                        REFERENCES commandes(id) ON DELETE CASCADE,
                    CONSTRAINT fk_ligne_commande_produit FOREIGN KEY (produit_id)
                        REFERENCES produits(id) ON DELETE RESTRICT
                ) ENGINE=InnoDB
                """
        };

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String sql : ddlStatements) {
                stmt.executeUpdate(sql);
            }
        } catch (SQLException e) {
            throw DatabaseException.fromSql("Erreur lors de l'initialisation du schéma MySQL", e);
        }
    }
}
