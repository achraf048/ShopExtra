package metier.service;

import dao.ProduitDAO;
import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.model.Produit;

public class ProduitService {

    private final ProduitDAO produitDAO;

    public ProduitService(ProduitDAO produitDAO) {
        this.produitDAO = produitDAO;
    }

    public Produit ajouter(Produit produit) {
        return produitDAO.ajouter(produit);
    }

    public Produit trouver(Long id) {
        return produitDAO.trouverParId(id)
                .orElseThrow(() -> new EntiteIntrouvableException("Produit introuvable : id=" + id));
    }

    public List<Produit> lister() {
        return produitDAO.lister();
    }

    public List<Produit> rechercherParNom(String nom) {
        return produitDAO.trouverParNom(nom);
    }

    public List<Produit> rechercherParCategorie(String categorie) {
        return produitDAO.trouverParCategorie(categorie);
    }

    public List<Produit> rechercherParPlagePrix(double min, double max) {
        return produitDAO.lister().stream()
                .filter(p -> p.calculerPrixFinal() >= min && p.calculerPrixFinal() <= max)
                .toList();
    }

    public void modifier(Produit produit) {
        trouver(produit.getId());
        produitDAO.mettreAJour(produit);
    }

    public void supprimer(Long id) {
        trouver(id);
        produitDAO.supprimer(id);
    }
}