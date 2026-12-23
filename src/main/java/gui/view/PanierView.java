package gui.view;

import gui.UiUtils;
import java.util.List;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import metier.model.Client;
import metier.model.Commande;
import metier.model.Panier;
import metier.model.Produit;
import metier.service.ClientService;
import metier.service.PanierService;
import metier.service.ProduitService;

public class PanierView extends VBox {

    private final ClientService clientService;
    private final ProduitService produitService;
    private final PanierService panierService;

    private final ComboBox<Client> clientSelector = new ComboBox<>();
    private final ObservableList<Produit> produitsData = FXCollections.observableArrayList();
    private final TableView<Produit> produitsTable = new TableView<>(produitsData);

    private final ObservableList<Panier.LignePanier> lignesData = FXCollections.observableArrayList();
    private final TableView<Panier.LignePanier> panierTable = new TableView<>(lignesData);

    private final Spinner<Integer> qtyToAddSpinner = new Spinner<>(1, 999, 1);
    private final Spinner<Integer> qtyEditSpinner = new Spinner<>(0, 999, 1);

    private final Label sousTotalLabel = new Label("0.00 DH");
    private final Label remiseLabel = new Label("0.00 DH");
    private final Label totalLabel = new Label("0.00 DH");

    private Panier panierCourant;

    public PanierView(ClientService clientService,
                      ProduitService produitService,
                      PanierService panierService) {
        this.clientService = clientService;
        this.produitService = produitService;
        this.panierService = panierService;

        setSpacing(16);

        Label title = new Label("Panier & Passage de Commande");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Sélectionnez un client, ajoutez des produits et validez la commande.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(2, title, subtitle);
        HBox clientBar = buildClientBar();

        VBox leftPane = buildCatalogPane();
        VBox rightPane = buildCartPane();
        HBox.setHgrow(leftPane, Priority.ALWAYS);
        HBox.setHgrow(rightPane, Priority.ALWAYS);

        HBox split = new HBox(16, leftPane, rightPane);
        VBox.setVgrow(split, Priority.ALWAYS);

        getChildren().addAll(header, clientBar, split);
    }

    private HBox buildClientBar() {
        Label lbl = new Label("Client actif :");
        lbl.getStyleClass().add("section-title");

        clientSelector.setPrefWidth(320);
        clientSelector.setPromptText("Choisir un client...");
        clientSelector.setOnAction(e -> loadSelectedClientCart());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refresh());

        HBox bar = new HBox(12, lbl, clientSelector, spacer, btnRefresh);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("card");
        return bar;
    }

    private VBox buildCatalogPane() {
        Label title = new Label("Catalogue des produits");
        title.getStyleClass().add("section-title");

        produitsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        produitsTable.setPlaceholder(new Label("Aucun produit disponible."));

        TableColumn<Produit, String> colNom = new TableColumn<>("Produit");
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));

        TableColumn<Produit, String> colCat = new TableColumn<>("Catégorie");
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie()));

        TableColumn<Produit, Number> colPrix = new TableColumn<>("Prix final");
        colPrix.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculerPrixFinal()));
        colPrix.setCellFactory(col -> moneyCell());

        TableColumn<Produit, Number> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStock()));
        colStock.setMaxWidth(75);

        produitsTable.getColumns().setAll(List.of(colNom, colCat, colPrix, colStock));

        qtyToAddSpinner.setEditable(true);
        qtyToAddSpinner.setPrefWidth(85);

        Button btnAdd = new Button("+ Ajouter au panier");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> addSelectedProduct());

        HBox controls = new HBox(10, new Label("Quantité :"), qtyToAddSpinner, btnAdd);
        controls.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(12, title, produitsTable, controls);
        box.getStyleClass().add("card");
        VBox.setVgrow(produitsTable, Priority.ALWAYS);
        return box;
    }

    private VBox buildCartPane() {
        Label title = new Label("Contenu du panier");
        title.getStyleClass().add("section-title");

        panierTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        panierTable.setPlaceholder(new Label("Le panier est vide."));

        TableColumn<Panier.LignePanier, String> colProd = new TableColumn<>("Produit");
        colProd.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getProduit().getNom()));

        TableColumn<Panier.LignePanier, Number> colPu = new TableColumn<>("Prix unit.");
        colPu.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getProduit().calculerPrixFinal()));
        colPu.setCellFactory(col -> moneyCell());

        TableColumn<Panier.LignePanier, Number> colQty = new TableColumn<>("Qté");
        colQty.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantite()));
        colQty.setMaxWidth(65);

        TableColumn<Panier.LignePanier, Number> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculerTotal()));
        colTotal.setCellFactory(col -> moneyCell());

        panierTable.getColumns().setAll(List.of(colProd, colPu, colQty, colTotal));
        panierTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                qtyEditSpinner.getValueFactory().setValue(newVal.getQuantite());
            }
        });

        qtyEditSpinner.setEditable(true);
        qtyEditSpinner.setPrefWidth(80);

        Button btnUpdateQty = new Button("Modifier qté");
        btnUpdateQty.getStyleClass().add("btn-secondary");
        btnUpdateQty.setOnAction(e -> updateSelectedLineQty());

        Button btnRemove = new Button("Retirer");
        btnRemove.getStyleClass().add("btn-danger");
        btnRemove.setOnAction(e -> removeSelectedLine());

        Button btnClear = new Button("Vider");
        btnClear.getStyleClass().add("btn-secondary");
        btnClear.setOnAction(e -> clearCart());

        HBox lineActions = new HBox(8, new Label("Qté :"), qtyEditSpinner, btnUpdateQty, btnRemove, btnClear);
        lineActions.setAlignment(Pos.CENTER_LEFT);

        totalLabel.getStyleClass().add("total-label");

        HBox rowSousTotal = summaryRow("Sous-total (avant remise) :", sousTotalLabel);
        HBox rowRemise = summaryRow("Remises appliquées :", remiseLabel);
        HBox rowTotal = summaryRow("Total à payer :", totalLabel);

        Button btnValidate = new Button("Valider la commande");
        btnValidate.getStyleClass().add("btn-success");
        btnValidate.setMaxWidth(Double.MAX_VALUE);
        btnValidate.setOnAction(e -> validateCart());

        VBox summary = new VBox(6, new Separator(), rowSousTotal, rowRemise, rowTotal, btnValidate);

        VBox box = new VBox(12, title, panierTable, lineActions, summary);
        box.getStyleClass().add("card");
        VBox.setVgrow(panierTable, Priority.ALWAYS);
        return box;
    }

    private HBox summaryRow(String label, Label valueLabel) {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(8, new Label(label), spacer, valueLabel);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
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
        Client previous = clientSelector.getValue();
        List<Client> clients = clientService.lister();
        clientSelector.setItems(FXCollections.observableArrayList(clients));

        if (previous != null) {
            clients.stream()
                    .filter(c -> c.getId().equals(previous.getId()))
                    .findFirst()
                    .ifPresent(clientSelector::setValue);
        }
        if (clientSelector.getValue() == null && !clients.isEmpty()) {
            clientSelector.setValue(clients.get(0));
        }

        produitsData.setAll(produitService.lister());
        loadSelectedClientCart();
    }

    private void loadSelectedClientCart() {
        Client selected = clientSelector.getValue();
        if (selected == null) {
            panierCourant = null;
            lignesData.clear();
            updateTotals();
            return;
        }
        try {
            panierCourant = panierService.obtenirOuCreerPour(selected);
            lignesData.setAll(panierCourant.getLignes().values());
            updateTotals();
        } catch (Exception ex) {
            UiUtils.showError("Erreur panier", ex.getMessage());
        }
    }

    private void addSelectedProduct() {
        if (panierCourant == null) {
            UiUtils.showError("Client requis", "Veuillez d'abord sélectionner un client.");
            return;
        }
        Produit selected = produitsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Produit requis", "Veuillez sélectionner un produit dans le catalogue.");
            return;
        }
        int qty = qtyToAddSpinner.getValue();
        try {
            panierService.ajouterProduit(panierCourant, selected, qty);
            lignesData.setAll(panierCourant.getLignes().values());
            panierTable.refresh();
            updateTotals();
        } catch (Exception ex) {
            UiUtils.showError("Ajout impossible", ex.getMessage());
        }
    }

    private void updateSelectedLineQty() {
        if (panierCourant == null) return;
        Panier.LignePanier selected = panierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Sélection requise", "Veuillez sélectionner une ligne du panier.");
            return;
        }
        try {
            panierService.modifierQuantite(panierCourant, selected.getProduit(), qtyEditSpinner.getValue());
            lignesData.setAll(panierCourant.getLignes().values());
            panierTable.refresh();
            updateTotals();
        } catch (Exception ex) {
            UiUtils.showError("Modification impossible", ex.getMessage());
        }
    }

    private void removeSelectedLine() {
        if (panierCourant == null) return;
        Panier.LignePanier selected = panierTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Sélection requise", "Veuillez sélectionner un produit à retirer.");
            return;
        }
        try {
            panierService.retirerProduit(panierCourant, selected.getProduit());
            lignesData.setAll(panierCourant.getLignes().values());
            updateTotals();
        } catch (Exception ex) {
            UiUtils.showError("Erreur", ex.getMessage());
        }
    }

    private void clearCart() {
        if (panierCourant == null || panierCourant.estVide()) return;
        boolean confirmed = UiUtils.showConfirmation(
                "Vider le panier",
                "Vider tout le panier de " + panierCourant.getClient().getNom() + " ?",
                "Tous les articles en attente seront retirés."
        );
        if (confirmed) {
            try {
                panierService.vider(panierCourant);
                lignesData.clear();
                updateTotals();
            } catch (Exception ex) {
                UiUtils.showError("Erreur", ex.getMessage());
            }
        }
    }

    private void validateCart() {
        if (panierCourant == null) {
            UiUtils.showError("Client requis", "Veuillez sélectionner un client.");
            return;
        }
        try {
            Commande commande = panierService.valider(panierCourant);
            UiUtils.showInfo(
                    "Commande validée",
                    "Commande #" + commande.getId() + " validée pour " + commande.getClient().getNom()
                            + "\nTotal : " + UiUtils.formatDh(commande.calculerTotal())
            );
            refresh();
        } catch (Exception ex) {
            UiUtils.showError("Validation impossible", ex.getMessage());
        }
    }

    private void updateTotals() {
        if (panierCourant == null) {
            sousTotalLabel.setText(UiUtils.formatDh(0));
            remiseLabel.setText(UiUtils.formatDh(0));
            totalLabel.setText(UiUtils.formatDh(0));
            return;
        }
        double sousTotal = panierCourant.calculerSousTotal();
        double total = panierCourant.calculerTotal();
        double remise = Math.max(0.0, sousTotal - total);
        sousTotalLabel.setText(UiUtils.formatDh(sousTotal));
        remiseLabel.setText("- " + UiUtils.formatDh(remise));
        totalLabel.setText(UiUtils.formatDh(total));
    }
}
