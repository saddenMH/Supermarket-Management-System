package supermarket;

import java.sql.*;
import java.util.ArrayList;

public class SalesDAO {

    // INSERT (writes to Sales, then Sales_Info, as one transaction)
    public static void insertSale(String saleDate,
                                  int customerID,
                                  int workerID,
                                  int productID,
                                  int quantity) {

        String getPriceSql =
            "SELECT Price FROM Products WHERE ProductID=?";

        String insertSalesSql =
            "INSERT INTO Sales(SaleDate, CustomerID, WorkerID, TotalAmount, BranchID) " +
            "VALUES(?,?,?,?,?)";

        String insertInfoSql =
            "INSERT INTO Sales_Info(SalesID, ProductID, Quantity) " +
            "VALUES(?,?,?)";

        Connection con = null;

        try {
            con = DBConnection.connect();
            con.setAutoCommit(false);

            double price = 0.0;

            try (PreparedStatement ps = con.prepareStatement(getPriceSql)) {
                ps.setInt(1, productID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        price = rs.getDouble("Price");
                    }
                }
            }

            double totalAmount = price * quantity;

            int generatedSalesID;

            try (PreparedStatement ps = con.prepareStatement(
                    insertSalesSql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, saleDate);
                ps.setInt(2, customerID);
                ps.setInt(3, workerID);
                ps.setDouble(4, totalAmount);
                ps.setInt(5, 1); // BranchID — single branch for this project

                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        generatedSalesID = keys.getInt(1);
                    } else {
                        throw new SQLException("Could not retrieve SalesID.");
                    }
                }
            }

            try (PreparedStatement ps = con.prepareStatement(insertInfoSql)) {
                ps.setInt(1, generatedSalesID);
                ps.setInt(2, productID);
                ps.setInt(3, quantity);
                ps.executeUpdate();
            }

            con.commit();

        } catch (Exception e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    // SELECT ALL (joins Sales + Sales_Info; assumes one product line per sale)
    public static ArrayList<Sale> getSales() {

        ArrayList<Sale> list = new ArrayList<>();

        String sql =
            "SELECT s.SalesID, s.SaleDate, s.CustomerID, s.WorkerID, " +
            "si.ProductID, si.Quantity, s.TotalAmount " +
            "FROM Sales s " +
            "JOIN Sales_Info si ON s.SalesID = si.SalesID";

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                list.add(new Sale(
                    rs.getInt("SalesID"),
                    String.valueOf(rs.getDate("SaleDate")),
                    rs.getInt("CustomerID"),
                    rs.getInt("WorkerID"),
                    rs.getInt("ProductID"),
                    rs.getInt("Quantity"),
                    rs.getDouble("TotalAmount")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE (updates Sales header + the single Sales_Info line)
    public static void updateSale(int salesID,
                                  String saleDate,
                                  int customerID,
                                  int workerID,
                                  int productID,
                                  int quantity) {

        String getPriceSql =
            "SELECT Price FROM Products WHERE ProductID=?";

        String updateSalesSql =
            "UPDATE Sales SET SaleDate=?, CustomerID=?, WorkerID=?, TotalAmount=? " +
            "WHERE SalesID=?";

        String updateInfoSql =
            "UPDATE Sales_Info SET ProductID=?, Quantity=? WHERE SalesID=?";

        Connection con = null;

        try {
            con = DBConnection.connect();
            con.setAutoCommit(false);

            double price = 0.0;

            try (PreparedStatement ps = con.prepareStatement(getPriceSql)) {
                ps.setInt(1, productID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        price = rs.getDouble("Price");
                    }
                }
            }

            double totalAmount = price * quantity;

            try (PreparedStatement ps = con.prepareStatement(updateSalesSql)) {
                ps.setString(1, saleDate);
                ps.setInt(2, customerID);
                ps.setInt(3, workerID);
                ps.setDouble(4, totalAmount);
                ps.setInt(5, salesID);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = con.prepareStatement(updateInfoSql)) {
                ps.setInt(1, productID);
                ps.setInt(2, quantity);
                ps.setInt(3, salesID);
                ps.executeUpdate();
            }

            con.commit();

        } catch (Exception e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }

    // DELETE (removes Sales_Info line first, then the Sales header)
    public static void deleteSale(int salesID) {

        String deleteInfoSql =
            "DELETE FROM Sales_Info WHERE SalesID=?";

        String deleteSalesSql =
            "DELETE FROM Sales WHERE SalesID=?";

        Connection con = null;

        try {
            con = DBConnection.connect();
            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(deleteInfoSql)) {
                ps.setInt(1, salesID);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = con.prepareStatement(deleteSalesSql)) {
                ps.setInt(1, salesID);
                ps.executeUpdate();
            }

            con.commit();

        } catch (Exception e) {
            e.printStackTrace();
            if (con != null) {
                try {
                    con.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        } finally {
            if (con != null) {
                try {
                    con.setAutoCommit(true);
                    con.close();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        }
    }
}