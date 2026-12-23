package console;

import metier.service.StatistiqueService;

public class MenuStatistique {

    private final StatistiqueService statistiqueService;

    public MenuStatistique(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }

    public void afficher() {
        boolean retour = false;
        while (!retour) {
            ConsoleUtils.afficherTitre("Statistiques");
            System.out.println("1. Chiffre d'affaires par catégorie");
            System.out.println("2. Top 3 des produits les plus vendus");
            System.out.println("3. Panier moyen par client");
            System.out.println("4. Nombre de commandes par statut");
            System.out.println("5. Taux d'abandon des paniers");
            System.out.println("0. Retour");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            switch (choix) {
                case 1 -> statistiqueService.chiffreAffairesParCategorie()
                        .forEach((k, v) -> System.out.println("  " + k + " : " + v + " DH"));
                case 2 -> statistiqueService.topTroisProduitsVendus()
                        .forEach(System.out::println);
                case 3 -> statistiqueService.panierMoyenParClient()
                        .forEach((k, v) -> System.out.println("  " + k + " : " + v + " DH"));
                case 4 -> statistiqueService.nombreCommandesParStatut()
                        .forEach((k, v) -> System.out.println("  " + k + " : " + v));
                case 5 -> System.out.println("  Taux d'abandon : "
                        + (statistiqueService.tauxAbandonPaniers() * 100) + " %");
                case 0 -> retour = true;
                default -> System.out.println("Choix invalide.");
            }
            if (!retour) ConsoleUtils.pause();
        }
    }
}