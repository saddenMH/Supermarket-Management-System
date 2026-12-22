package supermarket;

import java.sql.*;
import java.util.ArrayList;

public class InventoryDAO {

    // INSERT
    public static void insertInventory(int productID,
                                       int warehouseID,
                                       int quantity,
                                       int minStockLevel) {

        String sql =
            "INSERT INTO Inventory(ProductID, WarehouseID, Quantity, MinStockLevel) " +
            "VALUES(?,?,?,?)";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setInt(2, warehouseID);
            ps.setInt(3, quantity);
            ps.setInt(4, minStockLevel);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        checkAndCreateAlert(productID, warehouseID, quantity, minStockLevel);
    }

    // SELECT ALL
    public static ArrayList<Inventory> getInventoryRecords() {

        ArrayList<Inventory> list = new ArrayList<>();

        String sql =
            "SELECT ProductID, WarehouseID, Quantity, MinStockLevel, LastUpdated " +
            "FROM Inventory";

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                list.add(new Inventory(
                    rs.getInt("ProductID"),
                    rs.getInt("WarehouseID"),
                    rs.getInt("Quantity"),
                    rs.getInt("MinStockLevel"),
                    String.valueOf(rs.getTimestamp("LastUpdated"))
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE (composite key: ProductID + WarehouseID)
    public static void updateInventory(int productID,
                                       int warehouseID,
                                       int quantity,
                                       int minStockLevel) {

        String sql =
            "UPDATE Inventory " +
            "SET Quantity=?, MinStockLevel=? " +
            "WHERE ProductID=? AND WarehouseID=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, minStockLevel);
            ps.setInt(3, productID);
            ps.setInt(4, warehouseID);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }

        checkAndCreateAlert(productID, warehouseID, quantity, minStockLevel);
    }

    // DELETE (composite key: ProductID + WarehouseID)
    public static void deleteInventory(int productID, int warehouseID) {

        String sql =
            "DELETE FROM Inventory WHERE ProductID=? AND WarehouseID=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setInt(2, warehouseID);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Creates a low-stock Alert row if quantity has fallen to/below MinStockLevel.
    // Skips creating a duplicate if one was already logged today for this item.
    private static void checkAndCreateAlert(int productID,
                                             int warehouseID,
                                             int quantity,
                                             int minStockLevel) {

        if (quantity > minStockLevel) {
            return;
        }

        if (AlertsDAO.alertExistsToday(productID, warehouseID)) {
            return;
        }

        String message = "Low stock: Product " + productID +
                " at Warehouse " + warehouseID +
                " has " + quantity + " units (min required: " +
                minStockLevel + ").";

        AlertsDAO.insertAlert(productID, warehouseID, message);
    }
}