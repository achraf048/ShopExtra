package metier.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Commande {

    public enum Statut { EN_ATTENTE, VALIDEE, ANNULEE }

    private Long id;
    private Client client;
    private LocalDateTime dateCreation;
    private Statut statut;
    private final List<LigneCommande> lignes;

    public Commande(Long id, Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Une commande doit être rattachée à un client");
        }
        this.id = id;
        this.client = client;
        this.dateCreation = LocalDateTime.now();
        this.statut = Statut.EN_ATTENTE;
        this.lignes = new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Client getClient() { return client; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }

    public Statut getStatut() { return statut; }
    public void setStatut(Statut statut) { this.statut = statut; }

    public List<LigneCommande> getLignes() {
        return Collections.unmodifiableList(lignes);
    }

    public void ajouterLigne(Produit produit, int quantite, double prixUnitaire) {
        lignes.add(new LigneCommande(produit, quantite, prixUnitaire));
    }

    public double calculerTotal() {
        return lignes.stream()
                .mapToDouble(LigneCommande::calculerSousTotal)
                .sum();
    }

    public boolean estValidee() {
        return statut == Statut.VALIDEE;
    }

    public boolean estAnnulee() {
        return statut == Statut.ANNULEE;
    }

    @Override
    public String toString() {
        return "Commande #" + id + " - " + client.getNom() +
                " - " + dateCreation + " - " + statut +
                " - " + calculerTotal() + " DH";
    }

    public static class LigneCommande {
        private final Produit produit;
        private final int quantite;
        private final double prixUnitaire;

        public LigneCommande(Produit produit, int quantite, double prixUnitaire) {
            this.produit = produit;
            this.quantite = quantite;
            this.prixUnitaire = prixUnitaire;
        }

        public Produit getProduit() { return produit; }
        public int getQuantite() { return quantite; }
        public double getPrixUnitaire() { return prixUnitaire; }

        public double calculerSousTotal() {
            return prixUnitaire * quantite;
        }

        @Override
        public String toString() {
            return produit.getNom() + " x" + quantite + " @ " + prixUnitaire + " DH";
        }
    }
}