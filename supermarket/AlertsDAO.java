package supermarket;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

public class AlertsDAO {

    // INSERT — called automatically when inventory drops below MinStockLevel
    public static void insertAlert(int productID,
                                   int warehouseID,
                                   String message) {

        String sql =
            "INSERT INTO Alerts(ProductID, WarehouseID, AlertDate, Message) " +
            "VALUES(?,?,?,?)";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setInt(2, warehouseID);
            ps.setString(3, LocalDate.now().toString());
            ps.setString(4, message);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SELECT ALL — used to populate the low-stock alerts panel
    public static ArrayList<StockAlert> getAlerts() {

        ArrayList<StockAlert> list = new ArrayList<>();

        String sql =
            "SELECT AlertID, ProductID, WarehouseID, AlertDate, Message " +
            "FROM Alerts ORDER BY AlertID DESC";

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                list.add(new StockAlert(
                    rs.getInt("AlertID"),
                    rs.getInt("ProductID"),
                    rs.getInt("WarehouseID"),
                    String.valueOf(rs.getDate("AlertDate")),
                    rs.getString("Message")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // Avoids spamming duplicate alerts for the same product/warehouse on the same day
    public static boolean alertExistsToday(int productID, int warehouseID) {

        String sql =
            "SELECT COUNT(*) FROM Alerts " +
            "WHERE ProductID=? AND WarehouseID=? AND AlertDate=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setInt(2, warehouseID);
            ps.setString(3, LocalDate.now().toString());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}