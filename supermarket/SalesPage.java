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

public class SalesPage {

    private VBox root;

    private TextField salesIDField;
    private TextField customerIDField;
    private TextField workerIDField;
    private TextField productIDField;
    private TextField quantityField;

    private DatePicker saleDatePicker;

    private TableView<Sale> table;
    private ObservableList<Sale> data;

    private Label statusLabel;

    public SalesPage() {

        root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Sales Management");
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

        salesIDField = new TextField();
        salesIDField.setPromptText("Sales ID (for update/delete)");

        saleDatePicker = new DatePicker();

        customerIDField = new TextField();
        customerIDField.setPromptText("Customer ID");

        workerIDField = new TextField();
        workerIDField.setPromptText("Worker ID");

        productIDField = new TextField();
        productIDField.setPromptText("Product ID");

        quantityField = new TextField();
        quantityField.setPromptText("Quantity");

        form.add(new Label("Sales ID:"), 0, 0);
        form.add(salesIDField, 1, 0);

        form.add(new Label("Sale Date:"), 0, 1);
        form.add(saleDatePicker, 1, 1);

        form.add(new Label("Customer ID:"), 0, 2);
        form.add(customerIDField, 1, 2);

        form.add(new Label("Worker ID:"), 0, 3);
        form.add(workerIDField, 1, 3);

        form.add(new Label("Product ID:"), 0, 4);
        form.add(productIDField, 1, 4);

        form.add(new Label("Quantity:"), 0, 5);
        form.add(quantityField, 1, 5);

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

        TableColumn<Sale, Integer> colID =
                new TableColumn<>("Sales ID");

        TableColumn<Sale, String> colDate =
                new TableColumn<>("Sale Date");

        TableColumn<Sale, Integer> colCustomer =
                new TableColumn<>("Customer ID");

        TableColumn<Sale, Integer> colWorker =
                new TableColumn<>("Worker ID");

        TableColumn<Sale, Integer> colProduct =
                new TableColumn<>("Product ID");

        TableColumn<Sale, Integer> colQuantity =
                new TableColumn<>("Quantity");

        TableColumn<Sale, Double> colTotal =
                new TableColumn<>("Total Amount");

        colID.setCellValueFactory(
                new PropertyValueFactory<>("salesID"));

        colDate.setCellValueFactory(
                new PropertyValueFactory<>("saleDate"));

        colCustomer.setCellValueFactory(
                new PropertyValueFactory<>("customerID"));

        colWorker.setCellValueFactory(
                new PropertyValueFactory<>("workerID"));

        colProduct.setCellValueFactory(
                new PropertyValueFactory<>("productID"));

        colQuantity.setCellValueFactory(
                new PropertyValueFactory<>("quantity"));

        colTotal.setCellValueFactory(
                new PropertyValueFactory<>("totalAmount"));

        table.getColumns().addAll(
                colID,
                colDate,
                colCustomer,
                colWorker,
                colProduct,
                colQuantity,
                colTotal
        );

        data = FXCollections.observableArrayList();
        table.setItems(data);

        table.setOnMouseClicked(e -> {

            Sale selected =
                    table.getSelectionModel().getSelectedItem();

            if (selected != null) {

                salesIDField.setText(
                        String.valueOf(selected.getSalesID()));

                customerIDField.setText(
                        String.valueOf(selected.getCustomerID()));

                workerIDField.setText(
                        String.valueOf(selected.getWorkerID()));

                productIDField.setText(
                        String.valueOf(selected.getProductID()));

                quantityField.setText(
                        String.valueOf(selected.getQuantity()));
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

            String date =
                    Validator.requireDate(
                            saleDatePicker.getValue(), "Sale Date")
                            .toString();

            int customerID =
                    Validator.requirePositiveInt(
                            customerIDField.getText(), "Customer ID");

            int workerID =
                    Validator.requirePositiveInt(
                            workerIDField.getText(), "Worker ID");

            int productID =
                    Validator.requirePositiveInt(
                            productIDField.getText(), "Product ID");

            int quantity =
                    Validator.requirePositiveInt(
                            quantityField.getText(), "Quantity");

            SalesDAO.insertSale(
                    date,
                    customerID,
                    workerID,
                    productID,
                    quantity
            );

            statusLabel.setText("Sale added.");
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

            int salesID =
                    Validator.requirePositiveInt(
                            salesIDField.getText(), "Sales ID");

            String date =
                    Validator.requireDate(
                            saleDatePicker.getValue(), "Sale Date")
                            .toString();

            int customerID =
                    Validator.requirePositiveInt(
                            customerIDField.getText(), "Customer ID");

            int workerID =
                    Validator.requirePositiveInt(
                            workerIDField.getText(), "Worker ID");

            int productID =
                    Validator.requirePositiveInt(
                            productIDField.getText(), "Product ID");

            int quantity =
                    Validator.requirePositiveInt(
                            quantityField.getText(), "Quantity");

            SalesDAO.updateSale(
                    salesID,
                    date,
                    customerID,
                    workerID,
                    productID,
                    quantity
            );

            statusLabel.setText("Sale updated.");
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

            int salesID =
                    Validator.requirePositiveInt(
                            salesIDField.getText(), "Sales ID");

            SalesDAO.deleteSale(salesID);

            statusLabel.setText("Sale deleted.");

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

        ArrayList<Sale> list =
                SalesDAO.getSales();

        data.addAll(list);

        statusLabel.setText(
                "Loaded " + list.size() + " records."
        );
    }

    private void clearForm() {

        salesIDField.clear();
        customerIDField.clear();
        workerIDField.clear();
        productIDField.clear();
        quantityField.clear();

        saleDatePicker.setValue(null);
    }

    public Parent getRoot() {
        return root;
    }
}