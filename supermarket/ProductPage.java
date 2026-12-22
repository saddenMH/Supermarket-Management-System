package supermarket;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;

import java.io.File;
import java.util.ArrayList;

public class ProductPage {

  //Image paths
    private static final String BASE            = "C:/Users/besan22/eclipse-workspace/java/supermarket/images/";
    private static final String IMG_HOME        = BASE + "home_store.jpeg";   // FIXED: was duplicated
    private static final String IMG_LOGO        = BASE + "info_logo.jpeg";
    private static final String IMG_INVENTORY   = BASE + "inventory.jpeg";
    private static final String IMG_SUPERMARKET = BASE + "supermarket.jpeg";
    private static final String IMG_SALES       = BASE + "sales.jpeg";
    private static final String IMG_BAKERY      = BASE + "bakery.jpeg";

    private VBox root;

    private TextField idField;
    private TextField nameField;
    private TextField priceField;
    private TextField categoryField;
    private TextField supplierField;

    private TableView<Product> table;
    private ObservableList<Product> data;
    private Label statusLabel;

    public ProductPage() {
        root = new VBox(20);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8f9fa;");

        HBox titleBar = new HBox(15);
        titleBar.setAlignment(Pos.CENTER_LEFT);
        ImageView logoView = loadImage(IMG_LOGO, 50, 50);
        Label title = new Label("Supermarket — Product Management");
        title.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #1b4332;");
        titleBar.getChildren().addAll(logoView, title);

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12); form.setPadding(new Insets(20));
        form.setStyle("-fx-background-color: #ffffff; -fx-background-radius: 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 3);");

        idField       = styledField("Product ID (for update/delete)");
        nameField     = styledField("Product Name");
        priceField    = styledField("Price (e.g. 9.99)");
        categoryField = styledField("Category ID");
        supplierField = styledField("Supplier ID");

        form.add(makeLabel("Product ID:"),  0, 0); form.add(idField,       1, 0);
        form.add(makeLabel("Name:"),        0, 1); form.add(nameField,     1, 1);
        form.add(makeLabel("Price:"),       0, 2); form.add(priceField,    1, 2);
        form.add(makeLabel("Category ID:"), 0, 3); form.add(categoryField, 1, 3);
        form.add(makeLabel("Supplier ID:"), 0, 4); form.add(supplierField, 1, 4);

        Button addBtn    = actionButton("Add",      "#2d6a4f", "#ffffff");
        Button updateBtn = actionButton("Update",   "#1d6fa4", "#ffffff");
        Button deleteBtn = actionButton("Delete",   "#c62828", "#ffffff");
        Button clearBtn  = actionButton("Clear",    "#555555", "#ffffff");
        Button loadBtn   = actionButton("Load All", "#f4d35e", "#1b4332");

        addBtn.setOnAction(e    -> handleAdd());
        updateBtn.setOnAction(e -> handleUpdate());
        deleteBtn.setOnAction(e -> handleDelete());
        clearBtn.setOnAction(e  -> clearForm());
        loadBtn.setOnAction(e   -> loadTable());

        HBox buttons = new HBox(12, addBtn, updateBtn, deleteBtn, clearBtn, loadBtn);
        buttons.setAlignment(Pos.CENTER_LEFT);

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #2d6a4f;");

        table = new TableView<>();
        table.setPrefHeight(320);
        table.setStyle("-fx-background-color: white; -fx-background-radius: 10;");

        TableColumn<Product, Integer> colID    = new TableColumn<>("Product ID");
        TableColumn<Product, String>  colName  = new TableColumn<>("Name");
        TableColumn<Product, Double>  colPrice = new TableColumn<>("Price");
        TableColumn<Product, Integer> colCat   = new TableColumn<>("Category ID");
        TableColumn<Product, Integer> colSup   = new TableColumn<>("Supplier ID");

        colID.setCellValueFactory(new PropertyValueFactory<>("productID"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colCat.setCellValueFactory(new PropertyValueFactory<>("categoryID"));
        colSup.setCellValueFactory(new PropertyValueFactory<>("supplierID"));

        colID.setPrefWidth(100); colName.setPrefWidth(200); colPrice.setPrefWidth(100);
        colCat.setPrefWidth(110); colSup.setPrefWidth(110);

        table.getColumns().addAll(colID, colName, colPrice, colCat, colSup);
        data = FXCollections.observableArrayList();
        table.setItems(data);

        table.setOnMouseClicked(e -> {
            Product s = table.getSelectionModel().getSelectedItem();
            if (s != null) {
                idField.setText(String.valueOf(s.getProductID()));
                nameField.setText(s.getName());
                priceField.setText(String.valueOf(s.getPrice()));
                categoryField.setText(String.valueOf(s.getCategoryID()));
                supplierField.setText(String.valueOf(s.getSupplierID()));
            }
        });

        root.getChildren().addAll(titleBar, form, buttons, statusLabel, table);
    }

    private ImageView loadImage(String path, double w, double h) {
        ImageView iv = new ImageView();
        try {
            File f = new File(path);
            if (f.exists()) {
                iv.setImage(new Image(f.toURI().toString(), w, h, true, true));
            } else {
                System.err.println("[ProductPage] Image not found: " + path);
            }
        } catch (Exception ex) {
            System.err.println("[ProductPage] Could not load: " + path + " — " + ex.getMessage());
        }
        iv.setFitWidth(w);
        iv.setFitHeight(h);
        iv.setPreserveRatio(true);
        return iv;
    }

    private void handleAdd() {
        try {
            String name = Validator.requireText(nameField.getText(), "Name");
            double price = Validator.requirePositiveDouble(priceField.getText(), "Price");
            int catID = Validator.requirePositiveInt(categoryField.getText(), "Category ID");
            int supID = Validator.requirePositiveInt(supplierField.getText(), "Supplier ID");
            ProductDAO.insertProduct(name, price, catID, supID);
            showStatus("Product added successfully!", false);
            clearForm(); loadTable();
        } catch (Validator.ValidationException ex) {
            showStatus(ex.getMessage(), true);
        } catch (Exception ex) {
            showStatus("Please enter valid numeric values.", true);
        }
    }

    private void handleUpdate() {
        try {
            int id = Validator.requirePositiveInt(idField.getText(), "Product ID");
            String name = Validator.requireText(nameField.getText(), "Name");
            double price = Validator.requirePositiveDouble(priceField.getText(), "Price");
            int catID = Validator.requirePositiveInt(categoryField.getText(), "Category ID");
            int supID = Validator.requirePositiveInt(supplierField.getText(), "Supplier ID");
            ProductDAO.updateProduct(id, name, price, catID, supID);
            showStatus("Product updated successfully!", false);
            clearForm(); loadTable();
        } catch (Validator.ValidationException ex) {
            showStatus(ex.getMessage(), true);
        } catch (Exception ex) {
            showStatus("Please fill all fields with valid values.", true);
        }
    }

    private void handleDelete() {
        try {
            int id = Validator.requirePositiveInt(idField.getText(), "Product ID");
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete product with ID " + id + "?", ButtonType.YES, ButtonType.NO);
            confirm.setTitle("Confirm Delete");
            confirm.showAndWait().ifPresent(btn -> {
                if (btn == ButtonType.YES) {
                    ProductDAO.deleteProduct(id);
                    showStatus("Product deleted.", false);
                    clearForm(); loadTable();
                }
            });
        } catch (Validator.ValidationException ex) {
            showStatus(ex.getMessage(), true);
        }
    }

    private void loadTable() {
        data.clear();
        ArrayList<Product> list = ProductDAO.getProducts();
        data.addAll(list);
        showStatus("Loaded " + list.size() + " products.", false);
    }

    private void clearForm() {
        idField.clear(); nameField.clear(); priceField.clear();
        categoryField.clear(); supplierField.clear();
    }

    private void showStatus(String msg, boolean isError) {
        statusLabel.setText(msg);
        statusLabel.setStyle("-fx-font-size: 13px;" +
            (isError ? "-fx-text-fill: #c62828;" : "-fx-text-fill: #2d6a4f;"));
    }

    private TextField styledField(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt); tf.setPrefWidth(280);
        tf.setStyle("-fx-background-radius: 6; -fx-border-color: #cccccc; -fx-border-radius: 6; -fx-padding: 8;");
        return tf;
    }

    private Label makeLabel(String text) {
        Label lbl = new Label(text);
        lbl.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #333333;");
        return lbl;
    }

    private Button actionButton(String text, String bg, String fg) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + bg + "; -fx-text-fill: " + fg + ";" +
            "-fx-font-size: 13px; -fx-font-weight: bold; -fx-padding: 9 20 9 20;" +
            "-fx-background-radius: 8; -fx-cursor: hand;");
        return btn;
    }

    public Parent getRoot() { return root; }
}