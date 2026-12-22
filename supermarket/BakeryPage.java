package supermarket;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.scene.*;
import java.util.ArrayList;

public class BakeryPage {

private VBox root;

private TextField productionIDField;
private TextField productIDField;
private TextField quantityField;
private TextField demandField;
private TextField wasteField;

private DatePicker productionDatePicker;

private TableView<BakeryProduction> table;
private ObservableList<BakeryProduction> data;

private Label statusLabel;

public BakeryPage() {

    root = new VBox(20);
    root.setPadding(new Insets(30));
    root.setStyle("-fx-background-color: #f8f9fa;");

    Label title = new Label("Bakery Production Management");
    title.setStyle(
        "-fx-font-size: 26px;" +
        "-fx-font-weight: bold;" +
        "-fx-text-fill: #1b4332;"
    );

    GridPane form = new GridPane();
    form.setHgap(15);
    form.setVgap(12);
    form.setPadding(new Insets(20));

    form.setStyle(
        "-fx-background-color: white;" +
        "-fx-background-radius: 10;"
    );

    productionIDField = new TextField();
    productionIDField.setPromptText("Production ID");

    productIDField = new TextField();
    productIDField.setPromptText("Product ID");

    productionDatePicker = new DatePicker();

    quantityField = new TextField();
    quantityField.setPromptText("Quantity");

    demandField = new TextField();
    demandField.setPromptText("Estimated Demand");

    wasteField = new TextField();
    wasteField.setPromptText("Waste Quantity");

    form.add(new Label("Production ID:"), 0, 0);
    form.add(productionIDField, 1, 0);

    form.add(new Label("Product ID:"), 0, 1);
    form.add(productIDField, 1, 1);

    form.add(new Label("Production Date:"), 0, 2);
    form.add(productionDatePicker, 1, 2);

    form.add(new Label("Quantity:"), 0, 3);
    form.add(quantityField, 1, 3);

    form.add(new Label("Estimated Demand:"), 0, 4);
    form.add(demandField, 1, 4);

    form.add(new Label("Waste Quantity:"), 0, 5);
    form.add(wasteField, 1, 5);

    Button addBtn = new Button("Add");
    Button updateBtn = new Button("Update");
    Button deleteBtn = new Button("Delete");
    Button loadBtn = new Button("Load All");
    Button clearBtn = new Button("Clear");
    Button chartBtn = new Button("Show Chart");

    addBtn.setOnAction(e -> handleAdd());
    updateBtn.setOnAction(e -> handleUpdate());
    deleteBtn.setOnAction(e -> handleDelete());
    loadBtn.setOnAction(e -> loadTable());
    clearBtn.setOnAction(e -> clearForm());
    chartBtn.setOnAction(e -> showChart());

    HBox buttons = new HBox(
            10,
            addBtn,
            updateBtn,
            deleteBtn,
            loadBtn,
            clearBtn,
            chartBtn
    );

    buttons.setAlignment(Pos.CENTER_LEFT);

    statusLabel = new Label();

    table = new TableView<>();

    TableColumn<BakeryProduction, Integer> colID =
            new TableColumn<>("Production ID");

    TableColumn<BakeryProduction, Integer> colProduct =
            new TableColumn<>("Product ID");

    TableColumn<BakeryProduction, String> colDate =
            new TableColumn<>("Production Date");

    TableColumn<BakeryProduction, Integer> colQuantity =
            new TableColumn<>("Quantity");

    TableColumn<BakeryProduction, Integer> colDemand =
            new TableColumn<>("Estimated Demand");

    TableColumn<BakeryProduction, Integer> colWaste =
            new TableColumn<>("Waste Quantity");

    colID.setCellValueFactory(
            new PropertyValueFactory<>("productionID"));

    colProduct.setCellValueFactory(
            new PropertyValueFactory<>("productID"));

    colDate.setCellValueFactory(
            new PropertyValueFactory<>("productionDate"));

    colQuantity.setCellValueFactory(
            new PropertyValueFactory<>("quantity"));

    colDemand.setCellValueFactory(
            new PropertyValueFactory<>("estimatedDemand"));

    colWaste.setCellValueFactory(
            new PropertyValueFactory<>("wasteQuantity"));

    table.getColumns().addAll(
            colID,
            colProduct,
            colDate,
            colQuantity,
            colDemand,
            colWaste
    );

    data = FXCollections.observableArrayList();
    table.setItems(data);

    table.setOnMouseClicked(e -> {

        BakeryProduction selected =
                table.getSelectionModel().getSelectedItem();

        if (selected != null) {

            productionIDField.setText(
                    String.valueOf(selected.getProductionID()));

            productIDField.setText(
                    String.valueOf(selected.getProductID()));

            quantityField.setText(
                    String.valueOf(selected.getQuantity()));

            demandField.setText(
                    String.valueOf(selected.getEstimatedDemand()));

            wasteField.setText(
                    String.valueOf(selected.getWasteQuantity()));
        }
    });

    root.getChildren().addAll(
            title,
            form,
            buttons,
            statusLabel,
            table
    );
}

private void handleAdd() {

    try {

        int productID =
                Validator.requirePositiveInt(
                        productIDField.getText(), "Product ID");

        String date =
                Validator.requireDate(
                        productionDatePicker.getValue(), "Production Date")
                        .toString();

        int quantity =
                Validator.requirePositiveInt(
                        quantityField.getText(), "Quantity");

        int demand =
                Validator.requireNonNegativeInt(
                        demandField.getText(), "Estimated Demand");

        int waste =
                Validator.requireNonNegativeInt(
                        wasteField.getText(), "Waste Quantity");

        if (waste > quantity) {
            statusLabel.setText("Waste Quantity cannot exceed Quantity.");
            return;
        }

        BakeryProductionDAO.insertProduction(
                productID,
                date,
                quantity,
                demand,
                waste
        );

        statusLabel.setText("Production record added.");
        clearForm();
        loadTable();

    } catch (Validator.ValidationException ex) {
        statusLabel.setText(ex.getMessage());
    } catch (Exception ex) {
        statusLabel.setText("Invalid data.");
    }
}

private void handleUpdate() {

    try {

        int productionID =
                Validator.requirePositiveInt(
                        productionIDField.getText(), "Production ID");

        int productID =
                Validator.requirePositiveInt(
                        productIDField.getText(), "Product ID");

        String date =
                Validator.requireDate(
                        productionDatePicker.getValue(), "Production Date")
                        .toString();

        int quantity =
                Validator.requirePositiveInt(
                        quantityField.getText(), "Quantity");

        int demand =
                Validator.requireNonNegativeInt(
                        demandField.getText(), "Estimated Demand");

        int waste =
                Validator.requireNonNegativeInt(
                        wasteField.getText(), "Waste Quantity");

        if (waste > quantity) {
            statusLabel.setText("Waste Quantity cannot exceed Quantity.");
            return;
        }

        BakeryProductionDAO.updateProduction(
                productionID,
                productID,
                date,
                quantity,
                demand,
                waste
        );

        statusLabel.setText("Record updated.");
        clearForm();
        loadTable();

    } catch (Validator.ValidationException ex) {
        statusLabel.setText(ex.getMessage());
    } catch (Exception ex) {
        statusLabel.setText("Update failed.");
    }
}

private void handleDelete() {

    try {

        int id =
                Validator.requirePositiveInt(
                        productionIDField.getText(), "Production ID");

        BakeryProductionDAO.deleteProduction(id);

        statusLabel.setText("Record deleted.");

        clearForm();
        loadTable();

    } catch (Validator.ValidationException ex) {
        statusLabel.setText(ex.getMessage());
    } catch (Exception ex) {
        statusLabel.setText("Delete failed.");
    }
}

private void loadTable() {

    data.clear();

    ArrayList<BakeryProduction> list =
            BakeryProductionDAO.getProductionRecords();

    data.addAll(list);

    statusLabel.setText(
            "Loaded " + list.size() + " records."
    );
}

private void clearForm() {

    productionIDField.clear();
    productIDField.clear();
    quantityField.clear();
    demandField.clear();
    wasteField.clear();

    productionDatePicker.setValue(null);
}

private void showChart() {

    Stage stage = new Stage();

    CategoryAxis xAxis = new CategoryAxis();
    NumberAxis yAxis = new NumberAxis();

    BarChart<String, Number> chart =
            new BarChart<>(xAxis, yAxis);

    chart.setTitle("Bakery Production");

    XYChart.Series<String, Number> series =
            new XYChart.Series<>();

    ArrayList<BakeryProduction> list =
            BakeryProductionDAO.getProductionRecords();

    for (BakeryProduction p : list) {

        series.getData().add(
                new XYChart.Data<>(
                        String.valueOf(p.getProductID()),
                        p.getQuantity()
                )
        );
    }

    chart.getData().add(series);

    Scene scene = new Scene(chart, 700, 500);

    stage.setScene(scene);
    stage.setTitle("Production Chart");
    stage.show();
}

public Parent getRoot() {
    return root;
}

}