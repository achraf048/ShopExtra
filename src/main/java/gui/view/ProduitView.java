package gui.view;

import gui.UiUtils;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import metier.model.Produit;
import metier.model.ProduitPremium;
import metier.model.ProduitStandard;
import metier.service.ProduitService;

public class ProduitView extends VBox {

    private static final String ALL_CATEGORIES = "Toutes les catégories";

    private final ProduitService produitService;
    private final ObservableList<Produit> produitsData = FXCollections.observableArrayList();
    private final TableView<Produit> table = new TableView<>(produitsData);

    private final TextField searchNameField = new TextField();
    private final ComboBox<String> categoryFilter = new ComboBox<>();
    private final TextField minPriceField = new TextField();
    private final TextField maxPriceField = new TextField();

    public ProduitView(ProduitService produitService) {
        this.produitService = produitService;
        setSpacing(16);

        Label title = new Label("Gestion des Produits");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Consultez, recherchez et gérez votre catalogue de produits.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(2, title, subtitle);
        HBox filterBar = buildFilterBar();
        HBox actionBar = buildActionBar();
        configureTable();

        VBox tableCard = new VBox(12, actionBar, table);
        tableCard.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(tableCard, Priority.ALWAYS);

        getChildren().addAll(header, filterBar, tableCard);
    }

    private HBox buildFilterBar() {
        searchNameField.setPromptText("Rechercher par nom...");
        searchNameField.setPrefWidth(200);

        categoryFilter.setPrefWidth(180);
        categoryFilter.setValue(ALL_CATEGORIES);

        minPriceField.setPromptText("Prix min (DH)");
        minPriceField.setPrefWidth(115);

        maxPriceField.setPromptText("Prix max (DH)");
        maxPriceField.setPrefWidth(115);

        Button btnFilter = new Button("Filtrer");
        btnFilter.getStyleClass().add("btn-primary");
        btnFilter.setOnAction(e -> applyFilters());

        Button btnReset = new Button("Réinitialiser");
        btnReset.getStyleClass().add("btn-secondary");
        btnReset.setOnAction(e -> resetFilters());

        HBox bar = new HBox(10, searchNameField, categoryFilter, minPriceField, maxPriceField, btnFilter, btnReset);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("card");
        return bar;
    }

    private HBox buildActionBar() {
        Button btnAdd = new Button("+ Ajouter un produit");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> openProductDialog(null));

        Button btnEdit = new Button("Modifier");
        btnEdit.getStyleClass().add("btn-secondary");
        btnEdit.setOnAction(e -> {
            Produit selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiUtils.showError("Sélection requise", "Veuillez sélectionner un produit à modifier.");
                return;
            }
            openProductDialog(selected);
        });

        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setOnAction(e -> deleteSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refresh());

        HBox bar = new HBox(10, btnAdd, btnEdit, btnDelete, spacer, btnRefresh);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void configureTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucun produit trouvé."));

        TableColumn<Produit, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        colId.setMaxWidth(70);

        TableColumn<Produit, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));

        TableColumn<Produit, String> colCat = new TableColumn<>("Catégorie");
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCategorie()));

        TableColumn<Produit, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof ProduitPremium ? "Premium" : "Standard"));

        TableColumn<Produit, Number> colPrixBase = new TableColumn<>("Prix de base");
        colPrixBase.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getPrixBase()));
        colPrixBase.setCellFactory(col -> moneyCell());

        TableColumn<Produit, String> colRemise = new TableColumn<>("Remise");
        colRemise.setCellValueFactory(c -> {
            if (c.getValue() instanceof ProduitPremium premium) {
                return new SimpleStringProperty(String.format("%.0f %%", premium.getTauxRemise() * 100));
            }
            return new SimpleStringProperty("—");
        });

        TableColumn<Produit, Number> colPrixFinal = new TableColumn<>("Prix final");
        colPrixFinal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calculerPrixFinal()));
        colPrixFinal.setCellFactory(col -> moneyCell());

        TableColumn<Produit, Number> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getStock()));
        colStock.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    int stock = item.intValue();
                    setText(String.valueOf(stock));
                    if (stock == 0) {
                        setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                    } else if (stock <= 5) {
                        setStyle("-fx-text-fill: #d97706; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
                    }
                }
            }
        });

        table.getColumns().setAll(List.of(colId, colNom, colCat, colType, colPrixBase, colRemise, colPrixFinal, colStock));
    }

    private TableCell<Produit, Number> moneyCell() {
        return new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : UiUtils.formatDh(item.doubleValue()));
            }
        };
    }

    public void refresh() {
        List<Produit> all = produitService.lister();
        updateCategories(all);
        applyFilters(all);
    }

    private void updateCategories(List<Produit> all) {
        String current = categoryFilter.getValue();
        Set<String> categories = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Produit p : all) {
            if (p.getCategorie() != null && !p.getCategorie().isBlank()) {
                categories.add(p.getCategorie());
            }
        }
        ObservableList<String> items = FXCollections.observableArrayList();
        items.add(ALL_CATEGORIES);
        items.addAll(categories);
        categoryFilter.setItems(items);
        if (current != null && items.contains(current)) {
            categoryFilter.setValue(current);
        } else {
            categoryFilter.setValue(ALL_CATEGORIES);
        }
    }

    private void applyFilters() {
        applyFilters(produitService.lister());
    }

    private void applyFilters(List<Produit> source) {
        String nameQuery = searchNameField.getText() == null ? "" : searchNameField.getText().trim().toLowerCase();
        String selectedCat = categoryFilter.getValue();
        Double minPrice = parseOptionalDouble(minPriceField.getText(), "Prix min");
        Double maxPrice = parseOptionalDouble(maxPriceField.getText(), "Prix max");
        if ((minPriceField.getText() != null && !minPriceField.getText().isBlank() && minPrice == null)
                || (maxPriceField.getText() != null && !maxPriceField.getText().isBlank() && maxPrice == null)) {
            return;
        }

        List<Produit> filtered = source.stream()
                .filter(p -> nameQuery.isEmpty() || p.getNom().toLowerCase().contains(nameQuery))
                .filter(p -> selectedCat == null || ALL_CATEGORIES.equals(selectedCat)
                        || p.getCategorie().equalsIgnoreCase(selectedCat))
                .filter(p -> minPrice == null || p.calculerPrixFinal() >= minPrice)
                .filter(p -> maxPrice == null || p.calculerPrixFinal() <= maxPrice)
                .toList();

        produitsData.setAll(filtered);
    }

    private Double parseOptionalDouble(String raw, String fieldName) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            double val = Double.parseDouble(raw.trim().replace(',', '.'));
            if (val < 0) {
                UiUtils.showError("Valeur invalide", fieldName + " doit être positif.");
                return null;
            }
            return val;
        } catch (NumberFormatException e) {
            UiUtils.showError("Valeur invalide", fieldName + " doit être un nombre valide.");
            return null;
        }
    }

    private void resetFilters() {
        searchNameField.clear();
        categoryFilter.setValue(ALL_CATEGORIES);
        minPriceField.clear();
        maxPriceField.clear();
        refresh();
    }

    private void openProductDialog(Produit existing) {
        Dialog<Produit> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouveau produit" : "Modifier le produit #" + existing.getId());
        dialog.setHeaderText(existing == null ? "Ajouter un produit au catalogue" : "Mettre à jour les informations du produit");

        ButtonType saveBtnType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        TextField nomField = new TextField(existing == null ? "" : existing.getNom());
        TextField catField = new TextField(existing == null ? "" : existing.getCategorie());
        TextField prixField = new TextField(existing == null ? "" : String.valueOf(existing.getPrixBase()));
        TextField stockField = new TextField(existing == null ? "" : String.valueOf(existing.getStock()));

        ComboBox<String> typeBox = new ComboBox<>(FXCollections.observableArrayList("Standard", "Premium"));
        boolean isPremium = existing instanceof ProduitPremium;
        typeBox.setValue(isPremium ? "Premium" : "Standard");

        TextField remiseField = new TextField(
                isPremium ? String.valueOf(((ProduitPremium) existing).getTauxRemise() * 100) : "10"
        );
        remiseField.setPromptText("Ex: 10 pour 10%");
        remiseField.setDisable(!isPremium);

        typeBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            remiseField.setDisable(!"Premium".equals(newVal));
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Catégorie :"), 0, 1);
        grid.add(catField, 1, 1);
        grid.add(new Label("Prix de base (DH) :"), 0, 2);
        grid.add(prixField, 1, 2);
        grid.add(new Label("Stock :"), 0, 3);
        grid.add(stockField, 1, 3);
        grid.add(new Label("Type :"), 0, 4);
        grid.add(typeBox, 1, 4);
        grid.add(new Label("Remise (%) :"), 0, 5);
        grid.add(remiseField, 1, 5);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveBtnType);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                buildProduitFromForm(existing, nomField, catField, prixField, stockField, typeBox, remiseField);
            } catch (Exception ex) {
                UiUtils.showError("Saisie invalide", ex.getMessage());
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                return buildProduitFromForm(existing, nomField, catField, prixField, stockField, typeBox, remiseField);
            }
            return null;
        });

        Optional<Produit> result = dialog.showAndWait();
        result.ifPresent(p -> {
            try {
                if (existing == null) {
                    produitService.ajouter(p);
                } else {
                    produitService.modifier(p);
                }
                refresh();
            } catch (Exception ex) {
                UiUtils.showError("Erreur base de données", ex.getMessage());
            }
        });
    }

    private Produit buildProduitFromForm(Produit existing,
                                         TextField nomField,
                                         TextField catField,
                                         TextField prixField,
                                         TextField stockField,
                                         ComboBox<String> typeBox,
                                         TextField remiseField) {
        String nom = nomField.getText().trim();
        String cat = catField.getText().trim();
        if (nom.isEmpty()) throw new IllegalArgumentException("Le nom du produit est obligatoire.");
        if (cat.isEmpty()) throw new IllegalArgumentException("La catégorie est obligatoire.");

        double prix;
        try {
            prix = Double.parseDouble(prixField.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le prix de base doit être un nombre valide.");
        }

        int stock;
        try {
            stock = Integer.parseInt(stockField.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Le stock doit être un entier valide.");
        }

        Long id = existing == null ? null : existing.getId();
        if ("Premium".equals(typeBox.getValue())) {
            double pct;
            try {
                pct = Double.parseDouble(remiseField.getText().trim().replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("La remise doit être un nombre entre 0 et 100.");
            }
            if (pct < 0 || pct > 100) {
                throw new IllegalArgumentException("La remise doit être comprise entre 0 % et 100 %.");
            }
            return new ProduitPremium(id, nom, cat, prix, stock, pct / 100.0);
        }
        return new ProduitStandard(id, nom, cat, prix, stock);
    }

    private void deleteSelected() {
        Produit selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Sélection requise", "Veuillez sélectionner un produit à supprimer.");
            return;
        }
        boolean confirmed = UiUtils.showConfirmation(
                "Confirmer la suppression",
                "Supprimer le produit \"" + selected.getNom() + "\" ?",
                "Cette action est irréversible."
        );
        if (confirmed) {
            try {
                produitService.supprimer(selected.getId());
                refresh();
            } catch (Exception ex) {
                UiUtils.showError("Suppression impossible", ex.getMessage());
            }
        }
    }
}
