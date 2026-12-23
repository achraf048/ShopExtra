package console;

import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.model.Client;
import metier.model.Commande;
import metier.service.ClientService;
import metier.service.CommandeService;

public class MenuCommande {

    private final ClientService clientService;
    private final CommandeService commandeService;

    public MenuCommande(ClientService clientService, CommandeService commandeService) {
        this.clientService = clientService;
        this.commandeService = commandeService;
    }

    public void afficher() {
        boolean retour = false;
        while (!retour) {
            ConsoleUtils.afficherTitre("Commandes");
            System.out.println("1. Lister toutes les commandes");
            System.out.println("2. Lister les commandes d'un client");
            System.out.println("3. Lister par statut");
            System.out.println("4. Détail d'une commande");
            System.out.println("5. Annuler une commande");
            System.out.println("0. Retour");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 1 -> afficherListe(commandeService.lister());
                    case 2 -> parClient();
                    case 3 -> parStatut();
                    case 4 -> detail();
                    case 5 -> annuler();
                    case 0 -> retour = true;
                    default -> System.out.println("Choix invalide.");
                }
            } catch (EntiteIntrouvableException | IllegalArgumentException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
            if (!retour) ConsoleUtils.pause();
        }
    }

    private void parClient() {
        List<Client> clients = clientService.lister();
        clients.forEach(c -> System.out.println("  #" + c.getId() + " - " + c));
        long id = ConsoleUtils.lireLong("Id du client : ");
        afficherListe(commandeService.listerParClient(id));
    }

    private void parStatut() {
        System.out.println("1 = EN_ATTENTE, 2 = VALIDEE, 3 = ANNULEE");
        int s = ConsoleUtils.lireEntier("Statut : ");
        Commande.Statut statut = switch (s) {
            case 1 -> Commande.Statut.EN_ATTENTE;
            case 2 -> Commande.Statut.VALIDEE;
            case 3 -> Commande.Statut.ANNULEE;
            default -> throw new IllegalArgumentException("Statut invalide");
        };
        afficherListe(commandeService.listerParStatut(statut));
    }

    private void detail() {
        long id = ConsoleUtils.lireLong("Id de la commande : ");
        Commande c = commandeService.trouver(id);
        System.out.println(c);
        c.getLignes().forEach(l -> System.out.println("  - " + l));
        System.out.println("  Total : " + c.calculerTotal() + " DH");
    }

    private void annuler() {
        long id = ConsoleUtils.lireLong("Id de la commande à annuler : ");
        commandeService.annuler(id);
        System.out.println("Commande annulée.");
    }

    private void afficherListe(List<Commande> commandes) {
        if (commandes.isEmpty()) {
            System.out.println("Aucune commande.");
            return;
        }
        commandes.forEach(c -> System.out.println("  " + c));
    }
}