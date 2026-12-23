package dao;

import java.util.List;
import metier.model.Produit;

public interface ProduitDAO extends Repository<Produit, Long> {
    List<Produit> trouverParCategorie(String categorie);
    List<Produit> trouverParNom(String nom);
    void mettreAJourStock(Long id, int nouveauStock);
}