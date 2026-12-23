package console;

import java.util.List;
import java.util.Map;
import metier.exception.EntiteIntrouvableException;
import metier.exception.PanierVideException;
import metier.exception.StockInsuffisantException;
import metier.model.Client;
import metier.model.Commande;
import metier.model.Panier;
import metier.model.Produit;
import metier.service.ClientService;
import metier.service.PanierService;
import metier.service.ProduitService;

public class MenuPanier {

    private final ClientService clientService;
    private final ProduitService produitService;
    private final PanierService panierService;

    private Client clientCourant;
    private Panier panierCourant;

    public MenuPanier(ClientService clientService,
                      ProduitService produitService,
                      PanierService panierService) {
        this.clientService = clientService;
        this.produitService = produitService;
        this.panierService = panierService;
    }

    public void afficher() {
        boolean retour = false;
        while (!retour) {
            ConsoleUtils.afficherTitre("Panier");
            System.out.println("Client courant : " +
                    (clientCourant == null ? "(aucun)" : clientCourant.getNom()));
            System.out.println("1. Choisir un client");
            System.out.println("2. Ajouter un produit au panier");
            System.out.println("3. Retirer un produit");
            System.out.println("4. Modifier une quantité");
            System.out.println("5. Vider le panier");
            System.out.println("6. Afficher le panier");
            System.out.println("7. Valider le panier (passer commande)");
            System.out.println("0. Retour");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 1 -> choisirClient();
                    case 2 -> ajouterProduit();
                    case 3 -> retirerProduit();
                    case 4 -> modifierQuantite();
                    case 5 -> vider();
                    case 6 -> afficherPanier();
                    case 7 -> valider();
                    case 0 -> retour = true;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (EntiteIntrouvableException | StockInsuffisantException
                     | PanierVideException | IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
            if (!retour) ConsoleUtils.pause();
        }
    }

    private boolean assurerClient() {
        if (clientCourant == null) {
            System.out.println("Veuillez d'abord choisir un client (option 1).");
            return false;
        }
        return true;
    }

    private void choisirClient() {
        List<Client> clients = clientService.lister();
        if (clients.isEmpty()) {
            System.out.println("Aucun client enregistré.");
            return;
        }
        clients.forEach(c -> System.out.println("  #" + c.getId() + " - " + c));
        long id = ConsoleUtils.lireLong("Id du client : ");
        Client c = clientService.trouver(id);
        this.clientCourant = c;
        this.panierCourant = panierService.obtenirOuCreerPour(c);
        System.out.println("Client courant : " + c.getNom());
    }

    private void ajouterProduit() {
        if (!assurerClient()) return;
        List<Produit> produits = produitService.lister();
        if (produits.isEmpty()) {
            System.out.println("Aucun produit disponible.");
            return;
        }
        produits.forEach(p -> System.out.println("  #" + p.getId() + " - " + p));
        long id = ConsoleUtils.lireLong("Id du produit : ");
        Produit p = produitService.trouver(id);
        int q = ConsoleUtils.lireEntierPositif("Quantité : ");
        panierService.ajouterProduit(panierCourant, p, q);
        System.out.println("Produit ajouté au panier.");
    }

    private void retirerProduit() {
        if (!assurerClient()) return;
        if (panierCourant.estVide()) {
            System.out.println("Le panier est vide.");
            return;
        }
        afficherLignes();
        long id = ConsoleUtils.lireLong("Id du produit à retirer : ");
        Produit p = produitService.trouver(id);
        panierService.retirerProduit(panierCourant, p);
        System.out.println("Produit retiré.");
    }

    private void modifierQuantite() {
        if (!assurerClient()) return;
        if (panierCourant.estVide()) {
            System.out.println("Le panier est vide.");
            return;
        }
        afficherLignes();
        long id = ConsoleUtils.lireLong("Id du produit : ");
        Produit p = produitService.trouver(id);
        int q = ConsoleUtils.lireEntierPositif("Nouvelle quantité (0 pour retirer) : ");
        panierService.modifierQuantite(panierCourant, p, q);
        System.out.println("Quantité mise à jour.");
    }

    private void vider() {
        if (!assurerClient()) return;
        panierService.vider(panierCourant);
        System.out.println("Panier vidé.");
    }

    private void afficherPanier() {
        if (!assurerClient()) return;
        if (panierCourant.estVide()) {
            System.out.println("Le panier est vide.");
            return;
        }
        afficherLignes();
        System.out.println("Sous-total : " + panierCourant.calculerSousTotal() + " DH");
        System.out.println("Total     : " + panierCourant.calculerTotal() + " DH");
    }

    private void afficherLignes() {
        Map<Produit, Panier.LignePanier> lignes = panierCourant.getLignes();
        lignes.values().forEach(l -> System.out.println(
                "  #" + l.getProduit().getId() + " - " + l.getProduit().getNom()
                        + " x" + l.getQuantite()
                        + " = " + l.calculerTotal() + " DH"));
    }

    private void valider() {
        if (!assurerClient()) return;
        Commande commande = panierService.valider(panierCourant);
        System.out.println("Commande validée : " + commande);
        System.out.println("Panier vidé.");
    }
}