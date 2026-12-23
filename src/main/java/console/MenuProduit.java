package console;

import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.exception.StockInsuffisantException;
import metier.model.Produit;
import metier.model.ProduitPremium;
import metier.model.ProduitStandard;
import metier.service.ProduitService;

public class MenuProduit {

    private final ProduitService produitService;

    public MenuProduit(ProduitService produitService) {
        this.produitService = produitService;
    }

    public void afficher() {
        boolean retour = false;
        while (!retour) {
            ConsoleUtils.afficherTitre("Produits");
            System.out.println("1. Lister les produits");
            System.out.println("2. Rechercher par nom");
            System.out.println("3. Rechercher par catégorie");
            System.out.println("4. Rechercher par plage de prix");
            System.out.println("5. Ajouter un produit");
            System.out.println("6. Modifier un produit");
            System.out.println("7. Supprimer un produit");
            System.out.println("0. Retour");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 1 -> lister();
                    case 2 -> rechercherParNom();
                    case 3 -> rechercherParCategorie();
                    case 4 -> rechercherParPlagePrix();
                    case 5 -> ajouter();
                    case 6 -> modifier();
                    case 7 -> supprimer();
                    case 0 -> retour = true;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (EntiteIntrouvableException | IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
            if (!retour) ConsoleUtils.pause();
        }
    }

    private void lister() {
        afficherListe(produitService.lister());
    }

    private void rechercherParNom() {
        String nom = ConsoleUtils.lireChaineObligatoire("Nom (ou partie) : ");
        afficherListe(produitService.rechercherParNom(nom));
    }

    private void rechercherParCategorie() {
        String cat = ConsoleUtils.lireChaineObligatoire("Catégorie : ");
        afficherListe(produitService.rechercherParCategorie(cat));
    }

    private void rechercherParPlagePrix() {
        double min = ConsoleUtils.lireDoublePositif("Prix min : ");
        double max = ConsoleUtils.lireDoublePositif("Prix max : ");
        afficherListe(produitService.rechercherParPlagePrix(min, max));
    }

    private void afficherListe(List<Produit> produits) {
        if (produits.isEmpty()) {
            System.out.println("Aucun produit trouvé.");
            return;
        }
        produits.forEach(p -> System.out.println("  #" + p.getId() + " - " + p));
    }

    private void ajouter() {
        String nom = ConsoleUtils.lireChaineObligatoire("Nom : ");
        String categorie = ConsoleUtils.lireChaineObligatoire("Catégorie : ");
        double prix = ConsoleUtils.lireDoublePositif("Prix de base : ");
        int stock = ConsoleUtils.lireEntierPositif("Stock : ");
        System.out.println("Type : 1 = Standard, 2 = Premium");
        int type = ConsoleUtils.lireEntier("Type : ");

        Produit produit;
        if (type == 2) {
            double taux = ConsoleUtils.lireDouble("Taux de remise (0 à 1, ex: 0.10) : ");
            produit = new ProduitPremium(null, nom, categorie, prix, stock, taux);
        } else {
            produit = new ProduitStandard(null, nom, categorie, prix, stock);
        }
        produitService.ajouter(produit);
        System.out.println("Produit ajouté (id=" + produit.getId() + ").");
    }

    private void modifier() {
        long id = ConsoleUtils.lireLong("Id du produit à modifier : ");
        Produit p = produitService.trouver(id);
        System.out.println("Produit actuel : " + p);

        String nom = ConsoleUtils.lireChaine("Nouveau nom [" + p.getNom() + "] : ");
        if (!nom.isEmpty()) p.setNom(nom);

        String categorie = ConsoleUtils.lireChaine("Nouvelle catégorie [" + p.getCategorie() + "] : ");
        if (!categorie.isEmpty()) p.setCategorie(categorie);

        String prixStr = ConsoleUtils.lireChaine("Nouveau prix de base [" + p.getPrixBase() + "] : ");
        if (!prixStr.isEmpty()) p.setPrixBase(Double.parseDouble(prixStr.replace(',', '.')));

        String stockStr = ConsoleUtils.lireChaine("Nouveau stock [" + p.getStock() + "] : ");
        if (!stockStr.isEmpty()) p.setStock(Integer.parseInt(stockStr));

        produitService.modifier(p);
        System.out.println("Produit mis à jour.");
    }

    private void supprimer() {
        long id = ConsoleUtils.lireLong("Id du produit à supprimer : ");
        produitService.supprimer(id);
        System.out.println("Produit supprimé.");
    }
}