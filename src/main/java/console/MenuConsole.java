package console;

import metier.service.ClientService;
import metier.service.CommandeService;
import metier.service.PanierService;
import metier.service.ProduitService;
import metier.service.StatistiqueService;

public class MenuConsole {

    private final ProduitService produitService;
    private final ClientService clientService;
    private final PanierService panierService;
    private final CommandeService commandeService;
    private final StatistiqueService statistiqueService;

    public MenuConsole(ProduitService produitService,
                       ClientService clientService,
                       PanierService panierService,
                       CommandeService commandeService,
                       StatistiqueService statistiqueService) {
        this.produitService = produitService;
        this.clientService = clientService;
        this.panierService = panierService;
        this.commandeService = commandeService;
        this.statistiqueService = statistiqueService;
    }

    public void demarrer() {
        boolean quitter = false;
        while (!quitter) {
            ConsoleUtils.afficherTitre("ShopCore");
            System.out.println("1. Gérer les produits");
            System.out.println("2. Gérer les clients");
            System.out.println("3. Gérer un panier");
            System.out.println("4. Gérer les commandes");
            System.out.println("5. Statistiques");
            System.out.println("0. Quitter");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            switch (choix) {
                case 1 -> new MenuProduit(produitService).afficher();
                case 2 -> new MenuClient(clientService).afficher();
                case 3 -> new MenuPanier(clientService, produitService, panierService).afficher();
                case 4 -> new MenuCommande(clientService, commandeService).afficher();
                case 5 -> new MenuStatistique(statistiqueService).afficher();
                case 0 -> quitter = true;
                default -> System.out.println("Choix invalide.");
            }
        }
        System.out.println("Au revoir.");
    }
}