package supermarket;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import java.util.ArrayList;

public class InventoryPage {

    private VBox root;

    private TextField productIDField;
    private TextField warehouseIDField;
    private TextField quantityField;
    private TextField minStockField;

    private TableView<Inventory> table;
    private ObservableList<Inventory> data;

    private TableView<StockAlert> alertTable;
    private ObservableList<StockAlert> alertData;

    private Label statusLabel;

    public InventoryPage() {

        root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Inventory Management");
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

        productIDField = new TextField();
        productIDField.setPromptText("Product ID");

        warehouseIDField = new TextField();
        warehouseIDField.setPromptText("Warehouse ID");

        quantityField = new TextField();
        quantityField.setPromptText("Quantity");

        minStockField = new TextField();
        minStockField.setPromptText("Min Stock Level");

        form.add(new Label("Product ID:"), 0, 0);
        form.add(productIDField, 1, 0);

        form.add(new Label("Warehouse ID:"), 0, 1);
        form.add(warehouseIDField, 1, 1);

        form.add(new Label("Quantity:"), 0, 2);
        form.add(quantityField, 1, 2);

        form.add(new Label("Min Stock Level:"), 0, 3);
        form.add(minStockField, 1, 3);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button loadBtn = new Button("Load All");
        Button clearBtn = new Button("Clear");

        addBtn.setOnAction(e -> handleAdd());
        updateBtn.setOnAction(e -> handleUpdate());
        deleteBtn.setOnAction(e -> handleDelete());
        loadBtn.setOnAction(e -> loadTable());
        clearBtn.setOnAction(e -> clearForm());

        HBox buttons = new HBox(
                10,
                addBtn,
                updateBtn,
                deleteBtn,
                loadBtn,
                clearBtn
        );

        buttons.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label();

        table = new TableView<>();

        TableColumn<Inventory, Integer> colProduct =
                new TableColumn<>("Product ID");

        TableColumn<Inventory, Integer> colWarehouse =
                new TableColumn<>("Warehouse ID");

        TableColumn<Inventory, Integer> colQuantity =
                new TableColumn<>("Quantity");

        TableColumn<Inventory, Integer> colMinStock =
                new TableColumn<>("Min Stock Level");

        TableColumn<Inventory, String> colUpdated =
                new TableColumn<>("Last Updated");

        colProduct.setCellValueFactory(
                new PropertyValueFactory<>("productID"));

        colWarehouse.setCellValueFactory(
                new PropertyValueFactory<>("warehouseID"));

        colQuantity.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colMinStock.setCellValueFactory(
                new PropertyValueFactory<>("minStockLevel"));

        colUpdated.setCellValueFactory(
                new PropertyValueFactory<>("lastUpdated"));

        table.getColumns().addAll(
                colProduct,
                colWarehouse,
                colQuantity,
                colMinStock,
                colUpdated
        );

        data = FXCollections.observableArrayList();
        table.setItems(data);

        table.setOnMouseClicked(e -> {

            Inventory selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {

                productIDField.setText(
                        String.valueOf(selected.getProductID()));

                warehouseIDField.setText(
                        String.valueOf(selected.getWarehouseID()));

                quantityField.setText(
                        String.valueOf(selected.getQuantity()));

                minStockField.setText(
                        String.valueOf(selected.getMinStockLevel()));
            }
        });

        Label alertsTitle = new Label("⚠ Low Stock Alerts");
        alertsTitle.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #c62828;"
        );

        alertTable = new TableView<>();
        alertTable.setPrefHeight(180);

        TableColumn<StockAlert, Integer> colAlertID =
                new TableColumn<>("Alert ID");

        TableColumn<StockAlert, Integer> colAlertProduct =
                new TableColumn<>("Product ID");

        TableColumn<StockAlert, Integer> colAlertWarehouse =
                new TableColumn<>("Warehouse ID");

        TableColumn<StockAlert, String> colAlertDate =
                new TableColumn<>("Alert Date");

        TableColumn<StockAlert, String> colAlertMessage =
                new TableColumn<>("Message");

        colAlertID.setCellValueFactory(
                new PropertyValueFactory<>("alertID"));

        colAlertProduct.setCellValueFactory(
                new PropertyValueFactory<>("productID"));

        colAlertWarehouse.setCellValueFactory(
                new PropertyValueFactory<>("warehouseID"));

        colAlertDate.setCellValueFactory(
                new PropertyValueFactory<>("alertDate"));

        colAlertMessage.setCellValueFactory(
                new PropertyValueFactory<>("message"));

        colAlertMessage.setPrefWidth(350);

        alertTable.getColumns().addAll(
                colAlertID,
                colAlertProduct,
                colAlertWarehouse,
                colAlertDate,
                colAlertMessage
        );

        alertData = FXCollections.observableArrayList();
        alertTable.setItems(alertData);

        root.getChildren().addAll(
                title,
                form,
                buttons,
                statusLabel,
                table,
                alertsTitle,
                alertTable
        );

        loadAlerts();
    }

    private void handleAdd() {

        try {

            int productID =
                    Validator.requirePositiveInt(
                            productIDField.getText(), "Product ID");

            int warehouseID =
                    Validator.requirePositiveInt(
                            warehouseIDField.getText(), "Warehouse ID");

            int quantity =
                    Validator.requireNonNegativeInt(
                            quantityField.getText(), "Quantity");

            int minStock =
                    Validator.requireNonNegativeInt(
                            minStockField.getText(), "Min Stock Level");

            InventoryDAO.insertInventory(
                    productID,
                    warehouseID,
                    quantity,
                    minStock
            );

            statusLabel.setText("Inventory record added.");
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

            int productID =
                    Validator.requirePositiveInt(
                            productIDField.getText(), "Product ID");

            int warehouseID =
                    Validator.requirePositiveInt(
                            warehouseIDField.getText(), "Warehouse ID");

            int quantity =
                    Validator.requireNonNegativeInt(
                            quantityField.getText(), "Quantity");

            int minStock =
                    Validator.requireNonNegativeInt(
                            minStockField.getText(), "Min Stock Level");

            InventoryDAO.updateInventory(
                    productID,
                    warehouseID,
                    quantity,
                    minStock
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

            int productID =
                    Validator.requirePositiveInt(
                            productIDField.getText(), "Product ID");

            int warehouseID =
                    Validator.requirePositiveInt(
                            warehouseIDField.getText(), "Warehouse ID");

            InventoryDAO.deleteInventory(productID, warehouseID);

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

        ArrayList<Inventory> list =
                InventoryDAO.getInventoryRecords();

        data.addAll(list);

        statusLabel.setText(
                "Loaded " + list.size() + " records."
        );

        loadAlerts();
    }

    private void loadAlerts() {

        alertData.clear();

        ArrayList<StockAlert> list =
                AlertsDAO.getAlerts();

        alertData.addAll(list);
    }

    private void clearForm() {

        productIDField.clear();
        warehouseIDField.clear();
        quantityField.clear();
        minStockField.clear();
    }

    public Parent getRoot() {
        return root;
    }
}