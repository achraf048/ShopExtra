package gui.view;

import gui.UiUtils;
import java.util.List;
import java.util.Map;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import metier.model.Commande;
import metier.service.CommandeService;
import metier.service.StatistiqueService;

public class StatistiqueView extends VBox {

    private final StatistiqueService statistiqueService;
    private final CommandeService commandeService;

    private final Label kpiCaValue = new Label("0.00 DH");
    private final Label kpiOrdersValue = new Label("0");
    private final Label kpiValidatedValue = new Label("0");
    private final Label kpiAbandonValue = new Label("0.0 %");

    private final BarChart<String, Number> caByCategoryChart;
    private final PieChart statusPieChart = new PieChart();

    private final ListView<String> topProductsList = new ListView<>();
    private final TableView<Map.Entry<String, Double>> avgCartTable = new TableView<>();

    public StatistiqueView(StatistiqueService statistiqueService, CommandeService commandeService) {
        this.statistiqueService = statistiqueService;
        this.commandeService = commandeService;
        setSpacing(16);

        Label title = new Label("Tableau de Bord & Statistiques");
        title.getStyleClass().add("page-title");
        Label subtitle = new Label("Vue analytique des ventes, commandes et paniers en temps réel.");
        subtitle.getStyleClass().add("page-subtitle");

        Button btnRefresh = new Button("Actualiser");
        btnRefresh.getStyleClass().add("btn-secondary");
        btnRefresh.setOnAction(e -> refresh());

        Region headerSpacer = new Region();
        HBox.setHgrow(headerSpacer, Priority.ALWAYS);
        HBox header = new HBox(12, new VBox(2, title, subtitle), headerSpacer, btnRefresh);
        header.setAlignment(Pos.CENTER_LEFT);

        // KPI Row
        HBox kpiRow = new HBox(14,
                buildKpiCard("Chiffre d'affaires validé", kpiCaValue, true),
                buildKpiCard("Total commandes", kpiOrdersValue, false),
                buildKpiCard("Commandes validées", kpiValidatedValue, false),
                buildKpiCard("Taux d'abandon paniers", kpiAbandonValue, false)
        );

        // Charts Row
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Catégorie");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("CA (DH)");
        caByCategoryChart = new BarChart<>(xAxis, yAxis);
        caByCategoryChart.setTitle("Chiffre d'affaires par catégorie");
        caByCategoryChart.setLegendVisible(false);
        caByCategoryChart.setAnimated(false);

        statusPieChart.setTitle("Commandes par statut");
        statusPieChart.setAnimated(false);

        VBox barCard = new VBox(caByCategoryChart);
        barCard.getStyleClass().add("card");
        VBox.setVgrow(caByCategoryChart, Priority.ALWAYS);
        HBox.setHgrow(barCard, Priority.ALWAYS);

        VBox pieCard = new VBox(statusPieChart);
        pieCard.getStyleClass().add("card");
        VBox.setVgrow(statusPieChart, Priority.ALWAYS);
        HBox.setHgrow(pieCard, Priority.ALWAYS);

        HBox chartsRow = new HBox(14, barCard, pieCard);
        chartsRow.setPrefHeight(290);
        VBox.setVgrow(chartsRow, Priority.ALWAYS);

        // Bottom Row
        Label topTitle = new Label("Top 3 des produits les plus vendus");
        topTitle.getStyleClass().add("section-title");
        topProductsList.setPlaceholder(new Label("Aucune vente enregistrée."));
        VBox topCard = new VBox(10, topTitle, topProductsList);
        topCard.getStyleClass().add("card");
        VBox.setVgrow(topProductsList, Priority.ALWAYS);
        HBox.setHgrow(topCard, Priority.ALWAYS);

        Label avgTitle = new Label("Panier moyen par client");
        avgTitle.getStyleClass().add("section-title");
        configureAvgCartTable();
        VBox avgCard = new VBox(10, avgTitle, avgCartTable);
        avgCard.getStyleClass().add("card");
        VBox.setVgrow(avgCartTable, Priority.ALWAYS);
        HBox.setHgrow(avgCard, Priority.ALWAYS);

        HBox bottomRow = new HBox(14, topCard, avgCard);
        bottomRow.setPrefHeight(200);

        getChildren().addAll(header, kpiRow, chartsRow, bottomRow);
    }

    private VBox buildKpiCard(String labelText, Label valueLabel, boolean accent) {
        Label lbl = new Label(labelText);
        lbl.getStyleClass().add("kpi-label");
        valueLabel.getStyleClass().add(accent ? "kpi-value-accent" : "kpi-value");

        VBox card = new VBox(6, lbl, valueLabel);
        card.getStyleClass().add("kpi-card");
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private void configureAvgCartTable() {
        avgCartTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        avgCartTable.setPlaceholder(new Label("Aucune commande validée."));

        TableColumn<Map.Entry<String, Double>, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getKey()));

        TableColumn<Map.Entry<String, Double>, Number> colAvg = new TableColumn<>("Panier moyen");
        colAvg.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getValue()));
        colAvg.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : UiUtils.formatDh(item.doubleValue()));
            }
        });

        avgCartTable.getColumns().setAll(List.of(colClient, colAvg));
    }

    public void refresh() {
        Map<String, Double> caByCat = statistiqueService.chiffreAffairesParCategorie();
        Map<Commande.Statut, Long> byStatut = statistiqueService.nombreCommandesParStatut();
        List<String> top3 = statistiqueService.topTroisProduitsVendus();
        Map<String, Double> avgByClient = statistiqueService.panierMoyenParClient();
        double abandon = statistiqueService.tauxAbandonPaniers();

        double totalCa = caByCat.values().stream().mapToDouble(Double::doubleValue).sum();
        long totalOrders = commandeService.lister().size();
        long validatedOrders = byStatut.getOrDefault(Commande.Statut.VALIDEE, 0L);

        kpiCaValue.setText(UiUtils.formatDh(totalCa));
        kpiOrdersValue.setText(String.valueOf(totalOrders));
        kpiValidatedValue.setText(String.valueOf(validatedOrders));
        kpiAbandonValue.setText(String.format("%.1f %%", abandon * 100.0));

        // Update BarChart
        caByCategoryChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        caByCat.forEach((cat, ca) -> series.getData().add(new XYChart.Data<>(cat, ca)));
        caByCategoryChart.getData().add(series);

        // Update PieChart
        statusPieChart.getData().clear();
        byStatut.forEach((statut, count) ->
                statusPieChart.getData().add(new PieChart.Data(statut.name() + " (" + count + ")", count)));

        // Update Top 3
        topProductsList.setItems(FXCollections.observableArrayList(top3));

        // Update Avg Cart Table
        avgCartTable.setItems(FXCollections.observableArrayList(avgByClient.entrySet()));
    }
}
