package metier.service;

import dao.CommandeDAO;
import dao.PanierDAO;
import dao.ProduitDAO;
import metier.exception.EntiteIntrouvableException;
import metier.exception.PanierVideException;
import metier.model.Client;
import metier.model.Commande;
import metier.model.Panier;
import metier.model.Produit;

public class PanierService {

    private final PanierDAO panierDAO;
    private final CommandeDAO commandeDAO;
    private final ProduitDAO produitDAO;
    private final Object verrouValidation = new Object();

    public PanierService(PanierDAO panierDAO, CommandeDAO commandeDAO) {
        this(panierDAO, commandeDAO, null);
    }

    public PanierService(PanierDAO panierDAO, CommandeDAO commandeDAO, ProduitDAO produitDAO) {
        this.panierDAO = panierDAO;
        this.commandeDAO = commandeDAO;
        this.produitDAO = produitDAO;
    }

    public Panier obtenirOuCreerPour(Client client) {
        return panierDAO.trouverParClient(client.getId())
                .orElseGet(() -> panierDAO.ajouter(new Panier(null, client)));
    }

    public void ajouterProduit(Panier panier, Produit produit, int quantite) {
        panier.ajouterProduit(produit, quantite);
        panierDAO.mettreAJour(panier);
    }

    public void retirerProduit(Panier panier, Produit produit) {
        panier.retirerProduit(produit);
        panierDAO.mettreAJour(panier);
    }

    public void modifierQuantite(Panier panier, Produit produit, int quantite) {
        panier.modifierQuantite(produit, quantite);
        panierDAO.mettreAJour(panier);
    }

    public void vider(Panier panier) {
        panier.vider();
        panierDAO.mettreAJour(panier);
    }

    /**
     * Valide le panier : vérifie le stock, décrémente, crée la commande,
     * vide le panier. Tout ou rien.
     */
    public Commande valider(Panier panier) {
        synchronized (verrouValidation) {
            panier.verifierNonVide();

            // 1. vérifier tout le stock avant de toucher quoi que ce soit
            for (Panier.LignePanier ligne : panier.getLignes().values()) {
                Produit p = ligne.getProduit();
                if (produitDAO != null) {
                    Produit frais = produitDAO.trouverParId(p.getId())
                            .orElseThrow(() -> new EntiteIntrouvableException("Produit introuvable : id=" + p.getId()));
                    p.setStock(frais.getStock());
                }
                if (!p.estDisponible(ligne.getQuantite())) {
                    throw new metier.exception.StockInsuffisantException(
                            "Rupture pour " + p.getNom() +
                                    " : demandé " + ligne.getQuantite() +
                                    ", disponible " + p.getStock()
                    );
                }
            }

            // 2. décrémenter et construire la commande
            Commande commande = new Commande(null, panier.getClient());
            for (Panier.LignePanier ligne : panier.getLignes().values()) {
                Produit p = ligne.getProduit();
                p.decrementerStock(ligne.getQuantite());
                if (produitDAO != null) {
                    produitDAO.mettreAJourStock(p.getId(), p.getStock());
                }
                commande.ajouterLigne(p, ligne.getQuantite(), p.calculerPrixFinal());
            }
            commande.setStatut(Commande.Statut.VALIDEE);
            commandeDAO.ajouter(commande);

            // 3. vider le panier
            panier.vider();
            panierDAO.mettreAJour(panier);

            return commande;
        }
    }
}