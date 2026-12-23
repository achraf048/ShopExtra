package console;

import dao.ClientDAO;
import dao.CommandeDAO;
import dao.PanierDAO;
import dao.ProduitDAO;
import dao.mysql.ClientDAOMySQL;
import dao.mysql.CommandeDAOMySQL;
import dao.mysql.DatabaseConnection;
import dao.mysql.PanierDAOMySQL;
import dao.mysql.ProduitDAOMySQL;
import metier.model.Client;
import metier.model.ProduitPremium;
import metier.model.ProduitStandard;
import metier.service.ClientService;
import metier.service.CommandeService;
import metier.service.PanierService;
import metier.service.ProduitService;
import metier.service.StatistiqueService;

public class Main {

    public static void main(String[] args) {
        // 1. Initialisation du schéma MySQL
        DatabaseConnection.initializeSchema();

        // 2. DAOs MySQL
        ProduitDAO produitDAO = new ProduitDAOMySQL();
        ClientDAO clientDAO = new ClientDAOMySQL();
        PanierDAO panierDAO = new PanierDAOMySQL();
        CommandeDAO commandeDAO = new CommandeDAOMySQL();

        // 3. Services
        ProduitService produitService = new ProduitService(produitDAO);
        ClientService clientService = new ClientService(clientDAO);
        PanierService panierService = new PanierService(panierDAO, commandeDAO, produitDAO);
        CommandeService commandeService = new CommandeService(commandeDAO);
        StatistiqueService statistiqueService = new StatistiqueService(commandeDAO, panierDAO);

        // 4. Données initiales si la base est vide
        seedIfEmpty(produitService, clientService);

        // 5. Menu console
        MenuConsole menu = new MenuConsole(
                produitService, clientService,
                panierService, commandeService,
                statistiqueService
        );
        menu.demarrer();
    }

    public static void seedIfEmpty(ProduitService produitService, ClientService clientService) {
        if (produitService.lister().isEmpty()) {
            produitService.ajouter(new ProduitStandard(null, "Clavier", "Informatique", 250.0, 10));
            produitService.ajouter(new ProduitStandard(null, "Souris", "Informatique", 120.0, 20));
            produitService.ajouter(new ProduitPremium(null, "Écran 27\"", "Informatique", 1800.0, 5, 0.10));
            produitService.ajouter(new ProduitStandard(null, "Cahier", "Papeterie", 15.0, 100));
            produitService.ajouter(new ProduitPremium(null, "Stylo premium", "Papeterie", 50.0, 30, 0.20));
        }
        if (clientService.lister().isEmpty()) {
            clientService.ajouter(new Client(null, "Amine", "amine@mail.com", "0600000001"));
            clientService.ajouter(new Client(null, "Sara", "sara@mail.com", "0600000002"));
        }
    }
}
