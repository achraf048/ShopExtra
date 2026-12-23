package metier.model;

public class ProduitPremium extends Produit implements Remisable {

    private double tauxRemise; // ex: 0.10 pour 10%

    public ProduitPremium(Long id, String nom, String categorie, double prixBase, int stock, double tauxRemise) {
        super(id, nom, categorie, prixBase, stock);
        if (tauxRemise < 0 || tauxRemise > 1) {
            throw new IllegalArgumentException("Le taux de remise doit être entre 0 et 1");
        }
        this.tauxRemise = tauxRemise;
    }

    public double getTauxRemise() { return tauxRemise; }
    public void setTauxRemise(double tauxRemise) { this.tauxRemise = tauxRemise; }

    @Override
    public double calculerPrixFinal() {
        return getPrixBase() * (1 - tauxRemise);
    }
}