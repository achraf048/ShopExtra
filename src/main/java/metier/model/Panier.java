package metier.model;

import java.util.LinkedHashMap;
import java.util.Map;
import metier.exception.PanierVideException;
import metier.exception.StockInsuffisantException;

public class Panier {

    private Long id;
    private Client client;
    private final Map<Produit, LignePanier> lignes;

    public Panier(Long id, Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Un panier doit être rattaché à un client");
        }
        this.id = id;
        this.client = client;
        this.lignes = new LinkedHashMap<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }

    public Map<Produit, LignePanier> getLignes() {
        return lignes;
    }

    public boolean estVide() {
        return lignes.isEmpty();
    }

    public void ajouterProduit(Produit produit, int quantite) {
        if (produit == null) {
            throw new IllegalArgumentException("Le produit est obligatoire");
        }
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive");
        }

        LignePanier existante = lignes.get(produit);
        int quantiteTotale = (existante == null ? 0 : existante.getQuantite()) + quantite;

        if (!produit.estDisponible(quantiteTotale)) {
            throw new StockInsuffisantException(
                    "Stock insuffisant pour " + produit.getNom() +
                            " : demandé " + quantiteTotale + ", disponible " + produit.getStock()
            );
        }

        if (existante == null) {
            lignes.put(produit, new LignePanier(produit, quantite));
        } else {
            existante.setQuantite(quantiteTotale);
        }
    }

    public void retirerProduit(Produit produit) {
        lignes.remove(produit);
    }

    public void modifierQuantite(Produit produit, int nouvelleQuantite) {
        LignePanier ligne = lignes.get(produit);
        if (ligne == null) {
            throw new IllegalArgumentException("Ce produit n'est pas dans le panier");
        }
        if (nouvelleQuantite <= 0) {
            lignes.remove(produit);
            return;
        }
        if (!produit.estDisponible(nouvelleQuantite)) {
            throw new StockInsuffisantException(
                    "Stock insuffisant pour " + produit.getNom() +
                            " : demandé " + nouvelleQuantite + ", disponible " + produit.getStock()
            );
        }
        ligne.setQuantite(nouvelleQuantite);
    }

    public void vider() {
        lignes.clear();
    }

    public double calculerSousTotal() {
        return lignes.values().stream()
                .mapToDouble(LignePanier::calculerSousTotal)
                .sum();
    }

    public double calculerTotal() {
        return lignes.values().stream()
                .mapToDouble(LignePanier::calculerTotal)
                .sum();
    }

    public void verifierNonVide() {
        if (estVide()) {
            throw new PanierVideException("Le panier est vide");
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Panier de " + client.getNom() + " :\n");
        for (LignePanier ligne : lignes.values()) {
            sb.append("  - ").append(ligne).append("\n");
        }
        sb.append("  Sous-total : ").append(calculerSousTotal()).append(" DH\n");
        sb.append("  Total     : ").append(calculerTotal()).append(" DH");
        return sb.toString();
    }

    public static class LignePanier {
        private final Produit produit;
        private int quantite;

        public LignePanier(Produit produit, int quantite) {
            this.produit = produit;
            this.quantite = quantite;
        }

        public Produit getProduit() { return produit; }
        public int getQuantite() { return quantite; }
        public void setQuantite(int quantite) { this.quantite = quantite; }

        public double calculerSousTotal() {
            return produit.getPrixBase() * quantite;
        }

        public double calculerTotal() {
            return produit.calculerPrixFinal() * quantite;
        }

        @Override
        public String toString() {
            return produit.getNom() + " x" + quantite +
                    " = " + calculerTotal() + " DH";
        }
    }
}