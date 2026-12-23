package console;

import java.util.List;
import metier.exception.EntiteIntrouvableException;
import metier.model.Client;
import metier.service.ClientService;

public class MenuClient {

    private final ClientService clientService;

    public MenuClient(ClientService clientService) {
        this.clientService = clientService;
    }

    public void afficher() {
        boolean retour = false;
        while (!retour) {
            ConsoleUtils.afficherTitre("Clients");
            System.out.println("1. Lister les clients");
            System.out.println("2. Ajouter un client");
            System.out.println("3. Modifier un client");
            System.out.println("4. Supprimer un client");
            System.out.println("0. Retour");
            ConsoleUtils.afficherSeparateur();

            int choix = ConsoleUtils.lireEntier("Votre choix : ");
            try {
                switch (choix) {
                    case 1 -> lister();
                    case 2 -> ajouter();
                    case 3 -> modifier();
                    case 4 -> supprimer();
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
        List<Client> clients = clientService.lister();
        if (clients.isEmpty()) {
            System.out.println("Aucun client.");
            return;
        }
        clients.forEach(c -> System.out.println("  #" + c.getId() + " - " + c));
    }

    private void ajouter() {
        String nom = ConsoleUtils.lireChaineObligatoire("Nom : ");
        String email = ConsoleUtils.lireChaineObligatoire("Email : ");
        String tel = ConsoleUtils.lireChaine("Téléphone (optionnel) : ");
        Client c = clientService.ajouter(new Client(null, nom, email, tel));
        System.out.println("Client ajouté (id=" + c.getId() + ").");
    }

    private void modifier() {
        long id = ConsoleUtils.lireLong("Id du client à modifier : ");
        Client c = clientService.trouver(id);

        String nom = ConsoleUtils.lireChaine("Nouveau nom [" + c.getNom() + "] : ");
        if (!nom.isEmpty()) c.setNom(nom);

        String email = ConsoleUtils.lireChaine("Nouvel email [" + c.getEmail() + "] : ");
        if (!email.isEmpty()) c.setEmail(email);

        String tel = ConsoleUtils.lireChaine("Nouveau téléphone [" + c.getTelephone() + "] : ");
        if (!tel.isEmpty()) c.setTelephone(tel);

        clientService.modifier(c);
        System.out.println("Client mis à jour.");
    }

    private void supprimer() {
        long id = ConsoleUtils.lireLong("Id du client à supprimer : ");
        clientService.supprimer(id);
        System.out.println("Client supprimé.");
    }
}