package supermarket;

import java.sql.*;
import java.util.ArrayList;

public class BakeryProductionDAO {

    // INSERT
    public static void insertProduction(int productID,
                                        String productionDate,
                                        int quantity,
                                        int estimatedDemand,
                                        int wasteQuantity) {

        String sql =
            "INSERT INTO BakeryProduction(ProductID, ProductionDate, Quantity, EstimatedDemand, WasteQuantity) " +
            "VALUES(?,?,?,?,?)";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setString(2, productionDate);
            ps.setInt(3, quantity);
            ps.setInt(4, estimatedDemand);
            ps.setInt(5, wasteQuantity);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // SELECT ALL
    public static ArrayList<BakeryProduction> getProductionRecords() {

        ArrayList<BakeryProduction> list = new ArrayList<>();

        String sql =
            "SELECT ProductionID, ProductID, ProductionDate, Quantity, EstimatedDemand, WasteQuantity " +
            "FROM BakeryProduction";

        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                list.add(new BakeryProduction(
                    rs.getInt("ProductionID"),
                    rs.getInt("ProductID"),
                    rs.getString("ProductionDate"),
                    rs.getInt("Quantity"),
                    rs.getInt("EstimatedDemand"),
                    rs.getInt("WasteQuantity")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    // UPDATE
    public static void updateProduction(int productionID,
                                        int productID,
                                        String productionDate,
                                        int quantity,
                                        int estimatedDemand,
                                        int wasteQuantity) {

        String sql =
            "UPDATE BakeryProduction " +
            "SET ProductID=?, ProductionDate=?, Quantity=?, EstimatedDemand=?, WasteQuantity=? " +
            "WHERE ProductionID=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productID);
            ps.setString(2, productionDate);
            ps.setInt(3, quantity);
            ps.setInt(4, estimatedDemand);
            ps.setInt(5, wasteQuantity);
            ps.setInt(6, productionID);

            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public static void deleteProduction(int productionID) {

        String sql =
            "DELETE FROM BakeryProduction WHERE ProductionID=?";

        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productionID);
            ps.executeUpdate();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}