package gui;

import console.Main;
import dao.ClientDAO;
import dao.CommandeDAO;
import dao.PanierDAO;
import dao.ProduitDAO;
import dao.mysql.ClientDAOMySQL;
import dao.mysql.CommandeDAOMySQL;
import dao.mysql.DatabaseConnection;
import dao.mysql.PanierDAOMySQL;
import dao.mysql.ProduitDAOMySQL;
import gui.view.ClientView;
import gui.view.CommandeView;
import gui.view.PanierView;
import gui.view.ProduitView;
import gui.view.StatistiqueView;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import metier.service.ClientService;
import metier.service.CommandeService;
import metier.service.PanierService;
import metier.service.ProduitService;
import metier.service.StatistiqueService;

public class ShopExtraApp extends Application {

    private ProduitService produitService;
    private ClientService clientService;
    private PanierService panierService;
    private CommandeService commandeService;
    private StatistiqueService statistiqueService;

    private StackPane contentArea;
    private Label dbStatusLabel;

    private ProduitView produitView;
    private ClientView clientView;
    private PanierView panierView;
    private CommandeView commandeView;
    private StatistiqueView statistiqueView;

    private List<Button> navButtons;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        if (!ensureDatabaseConnected()) {
            Platform.exit();
            return;
        }

        initServices();
        Main.seedIfEmpty(produitService, clientService);

        produitView = new ProduitView(produitService);
        clientView = new ClientView(clientService);
        panierView = new PanierView(clientService, produitService, panierService);
        commandeView = new CommandeView(clientService, commandeService);
        statistiqueView = new StatistiqueView(statistiqueService, commandeService);

        BorderPane root = new BorderPane();
        root.getStyleClass().add("app-root");

        VBox sidebar = buildSidebar();
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        contentArea.setPadding(new Insets(24));

        root.setLeft(sidebar);
        root.setCenter(contentArea);

        Scene scene = new Scene(root, 1220, 780);
        var cssUrl = getClass().getResource("/gui/styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("ShopExtra — Gestion Commerciale");
        primaryStage.setMinWidth(1000);
        primaryStage.setMinHeight(680);
        primaryStage.setScene(scene);
        primaryStage.show();

        // Vue initiale : Produits
        selectNav(navButtons.get(0), produitView, produitView::refresh);
    }

    private boolean ensureDatabaseConnected() {
        try {
            DatabaseConnection.testConnection();
            DatabaseConnection.initializeSchema();
            return true;
        } catch (Exception e) {
            DatabaseConfigDialog dialog = new DatabaseConfigDialog(e.getMessage());
            Optional<Boolean> result = dialog.showAndWait();
            return result.orElse(false);
        }
    }

    private void initServices() {
        ProduitDAO produitDAO = new ProduitDAOMySQL();
        ClientDAO clientDAO = new ClientDAOMySQL();
        PanierDAO panierDAO = new PanierDAOMySQL();
        CommandeDAO commandeDAO = new CommandeDAOMySQL();

        produitService = new ProduitService(produitDAO);
        clientService = new ClientService(clientDAO);
        panierService = new PanierService(panierDAO, commandeDAO, produitDAO);
        commandeService = new CommandeService(commandeDAO);
        statistiqueService = new StatistiqueService(commandeDAO, panierDAO);
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox(8);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(235);
        sidebar.setPadding(new Insets(22, 16, 18, 16));

        Label brandTitle = new Label("ShopExtra");
        brandTitle.getStyleClass().add("brand-title");
        Label brandSubtitle = new Label("Gestion Commerciale");
        brandSubtitle.getStyleClass().add("brand-subtitle");
        VBox brandBox = new VBox(2, brandTitle, brandSubtitle);
        brandBox.setPadding(new Insets(0, 0, 16, 6));

        Button btnProduits = createNavButton("Produits");
        Button btnClients = createNavButton("Clients");
        Button btnPanier = createNavButton("Panier & Vente");
        Button btnCommandes = createNavButton("Commandes");
        Button btnStats = createNavButton("Statistiques");

        navButtons = List.of(btnProduits, btnClients, btnPanier, btnCommandes, btnStats);

        btnProduits.setOnAction(e -> selectNav(btnProduits, produitView, produitView::refresh));
        btnClients.setOnAction(e -> selectNav(btnClients, clientView, clientView::refresh));
        btnPanier.setOnAction(e -> selectNav(btnPanier, panierView, panierView::refresh));
        btnCommandes.setOnAction(e -> selectNav(btnCommandes, commandeView, commandeView::refresh));
        btnStats.setOnAction(e -> selectNav(btnStats, statistiqueView, statistiqueView::refresh));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Separator sep = new Separator();
        sep.getStyleClass().add("sidebar-separator");

        dbStatusLabel = new Label("● MySQL connecté");
        dbStatusLabel.getStyleClass().add("db-status-ok");

        Button btnDbConfig = new Button("Paramètres MySQL");
        btnDbConfig.getStyleClass().add("sidebar-secondary-btn");
        btnDbConfig.setMaxWidth(Double.MAX_VALUE);
        btnDbConfig.setOnAction(e -> openDbSettings());

        VBox footer = new VBox(8, sep, dbStatusLabel, btnDbConfig);
        footer.setAlignment(Pos.CENTER_LEFT);

        sidebar.getChildren().addAll(
                brandBox,
                btnProduits,
                btnClients,
                btnPanier,
                btnCommandes,
                btnStats,
                spacer,
                footer
        );
        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.getStyleClass().add("nav-button");
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        return btn;
    }

    private void selectNav(Button activeButton, Node view, Runnable onRefresh) {
        for (Button btn : navButtons) {
            btn.getStyleClass().remove("nav-button-active");
        }
        if (!activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
        contentArea.getChildren().setAll(view);
        try {
            onRefresh.run();
        } catch (Exception ex) {
            UiUtils.showError("Erreur de chargement", ex.getMessage());
        }
    }

    private void openDbSettings() {
        DatabaseConfigDialog dialog = new DatabaseConfigDialog(null);
        Optional<Boolean> updated = dialog.showAndWait();
        if (updated.orElse(false)) {
            try {
                DatabaseConnection.testConnection();
                dbStatusLabel.setText("● MySQL connecté");
                Main.seedIfEmpty(produitService, clientService);
                // Rafraîchir la vue active
                if (!contentArea.getChildren().isEmpty()) {
                    Node current = contentArea.getChildren().get(0);
                    if (current == produitView) produitView.refresh();
                    else if (current == clientView) clientView.refresh();
                    else if (current == panierView) panierView.refresh();
                    else if (current == commandeView) commandeView.refresh();
                    else if (current == statistiqueView) statistiqueView.refresh();
                }
                UiUtils.showInfo("Base de données", "Connexion MySQL mise à jour avec succès.");
            } catch (SQLException ex) {
                dbStatusLabel.setText("● MySQL déconnecté");
                UiUtils.showError("Erreur MySQL", ex.getMessage());
            }
        }
    }
}
