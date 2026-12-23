package metier.model;

public class ProduitStandard extends Produit {

    public ProduitStandard(Long id, String nom, String categorie, double prixBase, int stock) {
        super(id, nom, categorie, prixBase, stock);
    }

    @Override
    public double calculerPrixFinal() {
        return getPrixBase();
    }
}