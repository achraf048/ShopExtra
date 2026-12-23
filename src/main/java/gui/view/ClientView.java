package gui.view;

import gui.UiUtils;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import metier.model.Client;
import metier.service.ClientService;

public class ClientView extends VBox {

    private final ClientService clientService;
    private final ObservableList<Client> clientsData = FXCollections.observableArrayList();
    private final TableView<Client> table = new TableView<>(clientsData);
    private final TextField searchField = new TextField();

    private List<Client> allClients = List.of();

    public ClientView(ClientService clientService) {
        this.clientService = clientService;
        setSpacing(16);

        Label title = new Label("Gestion des Clients");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Ajoutez, modifiez ou recherchez les clients enregistrés.");
        subtitle.getStyleClass().add("page-subtitle");

        VBox header = new VBox(2, title, subtitle);
        HBox actionBar = buildActionBar();
        configureTable();

        VBox card = new VBox(12, actionBar, table);
        card.getStyleClass().add("card");
        VBox.setVgrow(table, Priority.ALWAYS);
        VBox.setVgrow(card, Priority.ALWAYS);

        getChildren().addAll(header, card);
    }

    private HBox buildActionBar() {
        Button btnAdd = new Button("+ Ajouter un client");
        btnAdd.getStyleClass().add("btn-primary");
        btnAdd.setOnAction(e -> openClientDialog(null));

        Button btnEdit = new Button("Modifier");
        btnEdit.getStyleClass().add("btn-secondary");
        btnEdit.setOnAction(e -> {
            Client selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                UiUtils.showError("Sélection requise", "Veuillez sélectionner un client à modifier.");
                return;
            }
            openClientDialog(selected);
        });

        Button btnDelete = new Button("Supprimer");
        btnDelete.getStyleClass().add("btn-danger");
        btnDelete.setOnAction(e -> deleteSelected());

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        searchField.setPromptText("Rechercher (nom, email, tél)...");
        searchField.setPrefWidth(240);
        searchField.textProperty().addListener((obs, oldVal, newVal) -> applyFilter());

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refresh());

        HBox bar = new HBox(10, btnAdd, btnEdit, btnDelete, spacer, searchField, btnRefresh);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void configureTable() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        table.setPlaceholder(new Label("Aucun client enregistré."));

        TableColumn<Client, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(c -> new SimpleLongProperty(c.getValue().getId()));
        colId.setMaxWidth(75);

        TableColumn<Client, String> colNom = new TableColumn<>("Nom");
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));

        TableColumn<Client, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));

        TableColumn<Client, String> colTel = new TableColumn<>("Téléphone");
        colTel.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTelephone() == null ? "" : c.getValue().getTelephone()));

        table.getColumns().setAll(List.of(colId, colNom, colEmail, colTel));
    }

    public void refresh() {
        allClients = clientService.lister();
        applyFilter();
    }

    private void applyFilter() {
        String q = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            clientsData.setAll(allClients);
            return;
        }
        clientsData.setAll(allClients.stream()
                .filter(c -> (c.getNom() != null && c.getNom().toLowerCase().contains(q))
                        || (c.getEmail() != null && c.getEmail().toLowerCase().contains(q))
                        || (c.getTelephone() != null && c.getTelephone().toLowerCase().contains(q)))
                .toList());
    }

    private void openClientDialog(Client existing) {
        Dialog<Client> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouveau client" : "Modifier le client #" + existing.getId());
        dialog.setHeaderText(existing == null ? "Créer une fiche client" : "Modifier les informations du client");

        ButtonType saveBtnType = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtnType, ButtonType.CANCEL);

        TextField nomField = new TextField(existing == null ? "" : existing.getNom());
        TextField emailField = new TextField(existing == null || existing.getEmail() == null ? "" : existing.getEmail());
        TextField telField = new TextField(existing == null || existing.getTelephone() == null ? "" : existing.getTelephone());

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));

        grid.add(new Label("Nom :"), 0, 0);
        grid.add(nomField, 1, 0);
        grid.add(new Label("Email :"), 0, 1);
        grid.add(emailField, 1, 1);
        grid.add(new Label("Téléphone :"), 0, 2);
        grid.add(telField, 1, 2);

        dialog.getDialogPane().setContent(grid);

        Button saveBtn = (Button) dialog.getDialogPane().lookupButton(saveBtnType);
        saveBtn.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (nomField.getText().trim().isEmpty()) {
                UiUtils.showError("Saisie invalide", "Le nom du client est obligatoire.");
                event.consume();
            } else if (emailField.getText().trim().isEmpty()) {
                UiUtils.showError("Saisie invalide", "L'email du client est obligatoire.");
                event.consume();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == saveBtnType) {
                return new Client(
                        existing == null ? null : existing.getId(),
                        nomField.getText().trim(),
                        emailField.getText().trim(),
                        telField.getText().trim()
                );
            }
            return null;
        });

        Optional<Client> result = dialog.showAndWait();
        result.ifPresent(c -> {
            try {
                if (existing == null) {
                    clientService.ajouter(c);
                } else {
                    clientService.modifier(c);
                }
                refresh();
            } catch (Exception ex) {
                UiUtils.showError("Erreur base de données", ex.getMessage());
            }
        });
    }

    private void deleteSelected() {
        Client selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            UiUtils.showError("Sélection requise", "Veuillez sélectionner un client à supprimer.");
            return;
        }
        boolean confirmed = UiUtils.showConfirmation(
                "Confirmer la suppression",
                "Supprimer le client \"" + selected.getNom() + "\" ?",
                "Son panier associé sera également supprimé."
        );
        if (confirmed) {
            try {
                clientService.supprimer(selected.getId());
                refresh();
            } catch (Exception ex) {
                UiUtils.showError("Suppression impossible", ex.getMessage());
            }
        }
    }
}
