CREATE DATABASE IF NOT EXISTS shopextra
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE shopextra;

CREATE TABLE IF NOT EXISTS produits (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    categorie VARCHAR(100) NOT NULL,
    prix_base DOUBLE NOT NULL CHECK (prix_base >= 0),
    stock INT NOT NULL CHECK (stock >= 0),
    type_produit VARCHAR(20) NOT NULL DEFAULT 'STANDARD',
    taux_remise DOUBLE NOT NULL DEFAULT 0.0 CHECK (taux_remise >= 0 AND taux_remise <= 1)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS clients (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(150) NOT NULL,
    email VARCHAR(150),
    telephone VARCHAR(50)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS paniers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id BIGINT NOT NULL UNIQUE,
    CONSTRAINT fk_panier_client FOREIGN KEY (client_id)
        REFERENCES clients(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS lignes_panier (
    panier_id BIGINT NOT NULL,
    produit_id BIGINT NOT NULL,
    quantite INT NOT NULL CHECK (quantite > 0),
    PRIMARY KEY (panier_id, produit_id),
    CONSTRAINT fk_ligne_panier_panier FOREIGN KEY (panier_id)
        REFERENCES paniers(id) ON DELETE CASCADE,
    CONSTRAINT fk_ligne_panier_produit FOREIGN KEY (produit_id)
        REFERENCES produits(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS commandes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    client_id BIGINT NOT NULL,
    date_creation DATETIME NOT NULL,
    statut VARCHAR(20) NOT NULL,
    CONSTRAINT fk_commande_client FOREIGN KEY (client_id)
        REFERENCES clients(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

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
) ENGINE=InnoDB;
