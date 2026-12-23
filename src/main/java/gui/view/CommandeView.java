package gui.view;

import gui.UiUtils;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import metier.model.Client;
import metier.model.Commande;
import metier.service.ClientService;
import metier.service.CommandeService;

public class CommandeView extends VBox {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final ClientService clientService;
    private final CommandeService commandeService;

    private final ComboBox<ClientFilterItem> clientFilter = new ComboBox<>();
    private final ComboBox<String> statutFilter = new ComboBox<>();

    private final ObservableList<Commande> commandesData = FXCollections.observableArrayList();
    private final TableView<Commande> commandesTable = new TableView<>(commandesData);

    private final ObservableList<Commande.LigneCommande> lignesData = FXCollections.observableArrayList();
    private final TableView<Commande.LigneCommande> lignesTable = new TableView<>(lignesData);
    private final Label detailHeaderLabel = new Label("Sélectionnez une commande pour afficher son détail");

    public CommandeView(ClientService clientService, CommandeService commandeService) {
        this.clientService = clientService;
        this.commandeService = commandeService;
        setSpacing(16);

        Label title = new Label("Gestion des Commandes");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Consultez l'historique des commandes, filtrez par client ou statut et gérez les annulations.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(2, title, subtitle);
        HBox filterBar = buildFilterBar();

        configureCommandesTable();
        configureLignesTable();

        VBox commandesCard = new VBox(10, commandesTable);
        commandesCard.getStyleClass().add("card");
        VBox.setVgrow(commandesTable, Priority.ALWAYS);
        VBox.setVgrow(commandesCard, Priority.ALWAYS);

        detailHeaderLabel.getStyleClass().add("section-title");
        VBox detailCard = new VBox(10, detailHeaderLabel, lignesTable);
        detailCard.getStyleClass().add("card");
        detailCard.setPrefHeight(220);
        VBox.setVgrow(lignesTable, Priority.ALWAYS);

        getChildren().addAll(header, filterBar, commandesCard, detailCard);
    }

    private HBox buildFilterBar() {
        clientFilter.setPrefWidth(220);
        clientFilter.setOnAction(e -> applyFilters());

        statutFilter.setItems(FXCollections.observableArrayList(
                "Tous les statuts",
                Commande.Statut.VALIDEE.name(),
                Commande.Statut.EN_ATTENTE.name(),
                Commande.Statut.ANNULEE.name()
        ));
        statutFilter.setValue("Tous les statuts");
        statutFilter.setOnAction(e -> applyFilters());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnCancelOrder = new Button("Annuler la commande");
        btnCancelOrder.getStyleClass().add("btn-danger");
        btnCancelOrder.setOnAction(e -> cancelSelectedOrder());

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refresh());

        HBox bar = new HBox(10, new Label("Client :"), clientFilter, new Label("Statut :"), statutFilter, spacer, btnCancelOrder, btnRefresh);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("card");
        return bar;
    }

    private void configureCommandesTable() {
        commandesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        commandesTable.setPlaceholder(new Label("Aucune commande trouvée."));

        TableColumn<Commande, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        colId.setMaxWidth(75);

        TableColumn<Commande, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getClient().getNom()));

        TableColumn<Commande, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getDateCreation() == null ? "" : c.getValue().getDateCreation().format(DATE_FMT)));

        TableColumn<Commande, String> colStatut = new TableColumn<>("Statut");
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut().name()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(item);
                    switch (item) {
                        case "VALIDEE" -> badge.getStyleClass().add("badge-validee");
                        case "ANNULEE" -> badge.getStyleClass().add("badge-annulee");
                        default -> badge.getStyleClass().add("badge-attente");
                    }
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        TableColumn<Commande, Number> colNb = new TableColumn<>("Articles");
        colNb.setCellValueFactory(c -> new SimpleIntegerProperty(
                c.getValue().getLignes().stream().mapToInt(Commande.LigneCommande::getQuantite).sum()));
        colNb.setMaxWidth(90);

        TableColumn<Commande, Number> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculerTotal()));
        colTotal.setCellFactory(col -> moneyCell());

        commandesTable.getColumns().setAll(List.of(colId, colClient, colDate, colStatut, colNb, colTotal));
        commandesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null) {
                detailHeaderLabel.setText("Sélectionnez une commande pour afficher son détail");
                lignesData.clear();
            } else {
                detailHeaderLabel.setText("Détail de la commande #" + newVal.getId()
                        + " — " + newVal.getClient().getNom()
                        + " (" + UiUtils.formatDh(newVal.calculerTotal()) + ")");
                lignesData.setAll(newVal.getLignes());
            }
        });
    }

    private void configureLignesTable() {
        lignesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        lignesTable.setPlaceholder(new Label("Aucune ligne à afficher."));

        TableColumn<Commande.LigneCommande, String> colProd = new TableColumn<>("Produit");
        colProd.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProduit().getNom()));

        TableColumn<Commande.LigneCommande, String> colCat = new TableColumn<>("Catégorie");
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProduit().getCategorie()));

        TableColumn<Commande.LigneCommande, Number> colQty = new TableColumn<>("Quantité");
        colQty.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantite()));
        colQty.setMaxWidth(90);

        TableColumn<Commande.LigneCommande, Number> colPu = new TableColumn<>("Prix unitaire");
        colPu.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrixUnitaire()));
        colPu.setCellFactory(col -> moneyCell());

        TableColumn<Commande.LigneCommande, Number> colSub = new TableColumn<>("Sous-total");
        colSub.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculerSousTotal()));
        colSub.setCellFactory(col -> moneyCell());

        lignesTable.getColumns().setAll(List.of(colProd, colCat, colQty, colPu, colSub));
    }

    private <T> TableCell<T, Number> moneyCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : UiUtils.formatDh(item.doubleValue()));
            }
        };
    }

    public void refresh() {
        ClientFilterItem previousClient = clientFilter.getValue();
        ObservableList<ClientFilterItem> items = FXCollections.observableArrayList();
        items.add(new ClientFilterItem(null, "Tous les clients"));
        for (Client c : clientService.lister()) {
            items.add(new ClientFilterItem(c.getId(), c.getNom()));
        }
        clientFilter.setItems(items);

        if (previousClient != null && previousClient.clientId() != null) {
            items.stream()
                    .filter(i -> previousClient.clientId().equals(i.clientId()))
                    .findFirst()
                    .ifPresentOrElse(clientFilter::setValue, () -> clientFilter.setValue(items.get(0)));
        } else {
            clientFilter.setValue(items.get(0));
        }

        applyFilters();
    }

    private void applyFilters() {
        ClientFilterItem selectedClient = clientFilter.getValue();
        String selectedStatut = statutFilter.getValue();

        List<Commande> list;
        if (selectedClient != null && selectedClient.clientId() != null) {
            list = commandeService.listerParClient(selectedClient.clientId());
        } else if (selectedStatut != null && !"Tous les statuts".equals(selectedStatut)) {
            list = commandeService.listerParStatut(Commande.Statut.valueOf(selectedStatut));
        } else {
            list = commandeService.lister();
        }

        if (selectedClient != null && selectedClient.clientId() != null
                && selectedStatut != null && !"Tous les statuts".equals(selectedStatut)) {
            Commande.Statut st = Commande.Statut.valueOf(selectedStatut);
            list = list.stream().filter(c -> c.getStatut() == st).toList();
        }

        commandesData.setAll(list);
        lignesData.clear();
        detailHeaderLabel.setText("Sélectionnez une commande pour afficher son détail");
    }

    private void cancelSelectedOrder() {
        Commande selected = commandesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Sélection requise", "Veuillez sélectionner une commande à annuler.");
            return;
        }
        if (selected.estAnnulee()) {
            UiUtils.showInfo("Déjà annulée", "Cette commande est déjà annulée.");
            return;
        }
        boolean confirmed = UiUtils.showConfirmation(
                "Annuler la commande",
                "Annuler la commande #" + selected.getId() + " ?",
                "Le statut passera à ANNULEE."
        );
        if (confirmed) {
            try {
                commandeService.annuler(selected.getId());
                applyFilters();
            } catch (Exception ex) {
                UiUtils.showError("Erreur", ex.getMessage());
            }
        }
    }

    private record ClientFilterItem(Long clientId, String label) {
        @Override
        public String toString() {
            return label;
        }
    }
}
