package gui;

import dao.mysql.DatabaseConnection;
import java.sql.SQLException;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class DatabaseConfigDialog extends Dialog<Boolean> {

    public DatabaseConfigDialog(String initialErrorMessage) {
        setTitle("Configuration MySQL");
        setHeaderText("Connexion à la base de données MySQL");

        ButtonType connectButtonType = new ButtonType("Enregistrer et connecter", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(connectButtonType, ButtonType.CANCEL);

        TextField urlField = new TextField(DatabaseConnection.getUrl());
        urlField.setPrefWidth(440);
        TextField userField = new TextField(DatabaseConnection.getUser());
        PasswordField passwordField = new PasswordField();
        passwordField.setText(DatabaseConnection.getPassword());

        Label statusLabel = new Label();
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(440);
        if (initialErrorMessage != null && !initialErrorMessage.isBlank()) {
            statusLabel.setText("Erreur : " + initialErrorMessage);
            statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
        }

        Button testBtn = new Button("Tester la connexion");
        testBtn.setOnAction(e -> {
            String prevUrl = DatabaseConnection.getUrl();
            String prevUser = DatabaseConnection.getUser();
            String prevPass = DatabaseConnection.getPassword();
            try {
                DatabaseConnection.configure(urlField.getText().trim(), userField.getText().trim(), passwordField.getText());
                DatabaseConnection.testConnection();
                statusLabel.setText("Connexion MySQL réussie !");
                statusLabel.setStyle("-fx-text-fill: #16a34a; -fx-font-weight: bold;");
            } catch (SQLException ex) {
                DatabaseConnection.configure(prevUrl, prevUser, prevPass);
                statusLabel.setText("Échec : " + ex.getMessage());
                statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            }
        });

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16, 16, 10, 16));

        grid.add(new Label("URL JDBC :"), 0, 0);
        grid.add(urlField, 1, 0);
        grid.add(new Label("Utilisateur :"), 0, 1);
        grid.add(userField, 1, 1);
        grid.add(new Label("Mot de passe :"), 0, 2);
        grid.add(passwordField, 1, 2);
        GridPane.setHgrow(urlField, Priority.ALWAYS);

        HBox testRow = new HBox(10, testBtn);
        VBox root = new VBox(12, grid, testRow, statusLabel);
        root.setPadding(new Insets(8));
        getDialogPane().setContent(root);

        Button okButton = (Button) getDialogPane().lookupButton(connectButtonType);
        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            String prevUrl = DatabaseConnection.getUrl();
            String prevUser = DatabaseConnection.getUser();
            String prevPass = DatabaseConnection.getPassword();
            try {
                DatabaseConnection.configure(urlField.getText().trim(), userField.getText().trim(), passwordField.getText());
                DatabaseConnection.testConnection();
                DatabaseConnection.initializeSchema();
            } catch (Exception ex) {
                DatabaseConnection.configure(prevUrl, prevUser, prevPass);
                statusLabel.setText("Échec de connexion : " + ex.getMessage());
                statusLabel.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
                event.consume();
            }
        });

        setResultConverter(btn -> btn == connectButtonType);
    }
}
