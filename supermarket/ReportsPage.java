package supermarket;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;

import java.sql.*;
import java.time.LocalDate;

public class ReportsPage {

    private VBox root;
    private Label statusLabel;

    public ReportsPage() {

        root = new VBox(25);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f8f9fa;");

        Label title = new Label("Reports & Analytics");
        title.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #1b4332;"
        );

        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #c62828;");

        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabPane.setStyle("-fx-background-color: white;");

        tabPane.getTabs().addAll(
            buildMonthlyRevenueTab(),
            buildTopProductsTab(),
            buildRevenueByCategoryTab(),
            buildBakeryProductionTab(),
            buildSalesPerWorkerTab()
        );

        root.getChildren().addAll(title, statusLabel, tabPane);
    }

    // ── TAB 1: Monthly Revenue (Line Chart) ──────────────────────
    private Tab buildMonthlyRevenueTab() {

        Tab tab = new Tab("📈 Monthly Revenue");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        Label desc = new Label("Total revenue grouped by month. Shows revenue trend over time.");
        desc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        // Date filter
        HBox filterBox = new HBox(10);
        filterBox.setAlignment(Pos.CENTER_LEFT);

        Label fromLabel = new Label("From:");
        fromLabel.setStyle("-fx-font-weight: bold;");
        DatePicker fromDate = new DatePicker(LocalDate.of(2026, 1, 1));

        Label toLabel = new Label("To:");
        toLabel.setStyle("-fx-font-weight: bold;");
        DatePicker toDate = new DatePicker(LocalDate.of(2026, 12, 31));
        Button loadBtn = actionButton("Load Chart");

        filterBox.getChildren().addAll(fromLabel, fromDate, toLabel, toDate, loadBtn);

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Month");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Revenue (₪)");

        LineChart<String, Number> chart = new LineChart<>(xAxis, yAxis);
        chart.setTitle("Monthly Revenue");
        chart.setPrefHeight(400);
        chart.setStyle("-fx-background-color: white;");

        loadBtn.setOnAction(e -> {
            chart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue");

            String sql =
                "SELECT DATE_FORMAT(SaleDate, '%Y-%m') AS Month, " +
                "SUM(TotalAmount) AS MonthlyRevenue " +
                "FROM Sales " +
                "WHERE SaleDate BETWEEN ? AND ? " +
                "GROUP BY DATE_FORMAT(SaleDate, '%Y-%m') " +
                "ORDER BY Month";

            try (Connection con = DBConnection.connect();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, fromDate.getValue().toString());
                ps.setString(2, toDate.getValue().toString());

                try (ResultSet rs = ps.executeQuery()) {

                    boolean hasData = false;
                    int rows = 0;
                    while (rs.next()) {

                            System.out.println(
                            "Month = " + rs.getString("Month") +
                            ", Revenue = " + rs.getDouble("MonthlyRevenue")
                        );

                        series.getData().add(new XYChart.Data<>(
                            rs.getString("Month"),
                            rs.getDouble("MonthlyRevenue")
                        ));

                        hasData = true;
                        rows++;
                    }

                    System.out.println("Monthly Revenue rows returned = " + rows);

                    if (!hasData) {
                        statusLabel.setText(
                            "No sales data found for selected date range."
                        );
                    } else {
                        statusLabel.setText("");
                    }
                }

            } catch (Exception ex) {
                statusLabel.setText("Error loading monthly revenue: " + ex.getMessage());
                ex.printStackTrace();
            }

            chart.getData().add(series);
        });

        content.getChildren().addAll(desc, filterBox, chart);
        tab.setContent(content);
        return tab;
    }

    // ── TAB 2: Top 10 Best-Selling Products (Bar Chart) ──────────
    private Tab buildTopProductsTab() {

        Tab tab = new Tab("🏆 Top Products");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        Label desc = new Label("Top 10 best-selling products by total quantity sold.");
        desc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        Button loadBtn = actionButton("Load Chart");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Product");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Total Quantity Sold");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Top 10 Best-Selling Products");
        chart.setPrefHeight(400);
        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: white;");

        loadBtn.setOnAction(e -> {
            chart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Quantity Sold");

            String sql =
                "SELECT p.Name AS ProductName, SUM(si.Quantity) AS TotalSold " +
                "FROM Sales_Info si " +
                "JOIN Products p ON si.ProductID = p.ProductID " +
                "GROUP BY p.ProductID, p.Name " +
                "ORDER BY TotalSold DESC " +
                "LIMIT 10";

            try (Connection con = DBConnection.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                boolean hasData = false;
                int rows = 0;
                while (rs.next()) {
                    series.getData().add(new XYChart.Data<>(
                        rs.getString("ProductName"),
                        rs.getInt("TotalSold")
                    ));
                    hasData = true;
                    rows++;                }
                System.out.println("Rows returned = " + rows);
                
                statusLabel.setText(hasData ? "" : "No sales data found.");

            } catch (Exception ex) {
                statusLabel.setText("Error loading top products: " + ex.getMessage());
                ex.printStackTrace();
            }

            chart.getData().add(series);
        });

        content.getChildren().addAll(desc, loadBtn, chart);
        tab.setContent(content);
        return tab;
    }

    // ── TAB 3: Revenue per Category (Pie Chart) ───────────────────
    private Tab buildRevenueByCategoryTab() {

        Tab tab = new Tab("🥧 Revenue by Category");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        Label desc = new Label("Total revenue contribution by each product category.");
        desc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        Button loadBtn = actionButton("Load Chart");

        PieChart chart = new PieChart();
        chart.setTitle("Revenue per Category");
        chart.setPrefHeight(420);
        chart.setStyle("-fx-background-color: white;");

        loadBtn.setOnAction(e -> {
            chart.getData().clear();

            String sql =
                "SELECT c.CategoryName, SUM(s.TotalAmount) AS TotalRevenue " +
                "FROM Sales s " +
                "JOIN Sales_Info si ON s.SalesID = si.SalesID " +
                "JOIN Products p    ON si.ProductID = p.ProductID " +
                "JOIN Categories c  ON p.CategoryID = c.CategoryID " +
                "GROUP BY c.CategoryID, c.CategoryName " +
                "ORDER BY TotalRevenue DESC";

            try (Connection con = DBConnection.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                boolean hasData = false;
                int rows = 0;
                while (rs.next()) {
                    chart.getData().add(new PieChart.Data(
                        rs.getString("CategoryName") +
                        " (₪" + String.format("%.0f", rs.getDouble("TotalRevenue")) + ")",
                        rs.getDouble("TotalRevenue")
                    ));
                    hasData = true;
                    rows++;
                }
                System.out.println("Rows returned = " + rows);
                statusLabel.setText(hasData ? "" : "No sales data found.");

            } catch (Exception ex) {
                statusLabel.setText("Error loading category revenue: " + ex.getMessage());
                ex.printStackTrace();
            }
        });

        content.getChildren().addAll(desc, loadBtn, chart);
        tab.setContent(content);
        return tab;
    }

    // ── TAB 4: Bakery Production vs Waste (Grouped Bar Chart) ────
    private Tab buildBakeryProductionTab() {

        Tab tab = new Tab("🥐 Bakery Production vs Waste");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        Label desc = new Label("Total produced quantity vs waste quantity per bakery product.");
        desc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        Button loadBtn = actionButton("Load Chart");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Product");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Quantity");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Bakery Production vs Waste");
        chart.setPrefHeight(400);
        chart.setStyle("-fx-background-color: white;");

        loadBtn.setOnAction(e -> {
            chart.getData().clear();

            XYChart.Series<String, Number> seriesProduced = new XYChart.Series<>();
            seriesProduced.setName("Produced");

            XYChart.Series<String, Number> seriesWaste = new XYChart.Series<>();
            seriesWaste.setName("Waste");

            String sql =
                "SELECT p.Name AS ProductName, " +
                "SUM(bp.Quantity) AS TotalProduced, " +
                "SUM(bp.WasteQuantity) AS TotalWasted " +
                "FROM BakeryProduction bp " +
                "JOIN Products p ON bp.ProductID = p.ProductID " +
                "GROUP BY p.ProductID, p.Name " +
                "ORDER BY TotalProduced DESC";

            try (Connection con = DBConnection.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                boolean hasData = false;
                int rows = 0;
                while (rs.next()) {
                    String name = rs.getString("ProductName");
                    seriesProduced.getData().add(new XYChart.Data<>(name, rs.getInt("TotalProduced")));
                    seriesWaste.getData().add(new XYChart.Data<>(name, rs.getInt("TotalWasted")));
                    hasData = true;
                    rows++;
                }
                System.out.println("Rows returned = " + rows);

                statusLabel.setText(hasData ? "" : "No bakery production data found.");

            } catch (Exception ex) {
                statusLabel.setText("Error loading bakery data: " + ex.getMessage());
                ex.printStackTrace();
            }

            chart.getData().addAll(seriesProduced, seriesWaste);
        });

        content.getChildren().addAll(desc, loadBtn, chart);
        tab.setContent(content);
        return tab;
    }

    // ── TAB 5: Sales per Worker (Bar Chart) ──────────────────────
    private Tab buildSalesPerWorkerTab() {

        Tab tab = new Tab("👷 Sales per Worker");

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));
        content.setStyle("-fx-background-color: white;");

        Label desc = new Label("Total revenue generated by each worker. Shows staff performance.");
        desc.setStyle("-fx-text-fill: #555555; -fx-font-size: 13px;");

        Button loadBtn = actionButton("Load Chart");

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Worker");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Total Revenue (₪)");

        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Sales Revenue per Worker");
        chart.setPrefHeight(400);
        chart.setLegendVisible(false);
        chart.setStyle("-fx-background-color: white;");

        loadBtn.setOnAction(e -> {
            chart.getData().clear();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Revenue");

            String sql =
                "SELECT w.Name AS WorkerName, " +
                "COUNT(s.SalesID) AS NumberOfSales, " +
                "SUM(s.TotalAmount) AS TotalRevenue " +
                "FROM Sales s " +
                "JOIN Workers w ON s.WorkerID = w.WorkerID " +
                "GROUP BY w.WorkerID, w.Name " +
                "ORDER BY TotalRevenue DESC";

            try (Connection con = DBConnection.connect();
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                boolean hasData = false;
                int rows = 0;
                while (rs.next()) {
                    series.getData().add(new XYChart.Data<>(
                        rs.getString("WorkerName"),
                        rs.getDouble("TotalRevenue")
                    ));
                    hasData = true;
                    rows++;
                }
                System.out.println("Rows returned = " + rows);

                statusLabel.setText(hasData ? "" : "No sales data found.");

            } catch (Exception ex) {
                statusLabel.setText("Error loading worker data: " + ex.getMessage());
                ex.printStackTrace();
            }

            chart.getData().add(series);
        });

        content.getChildren().addAll(desc, loadBtn, chart);
        tab.setContent(content);
        return tab;
    }

    // ── Helper ────────────────────────────────────────────────────
    private Button actionButton(String text) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: #2d6a4f;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 13px;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 9 20 9 20;" +
            "-fx-background-radius: 8;" +
            "-fx-cursor: hand;"
        );
        return btn;
    }

    public Parent getRoot() {
        return root;
    }
}