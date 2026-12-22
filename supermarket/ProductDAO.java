package supermarket;

import java.sql.*;
import java.util.ArrayList;

public class ProductDAO {

    // insert
    public static void insertProduct(String name, double price,
                                     int categoryID, int supplierID) {
        String sql = "INSERT INTO Products(Name,Price,CategoryID,SupplierID) VALUES(?,?,?,?)";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, categoryID);
            ps.setInt(4, supplierID);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public static ArrayList<Product> getProducts() {
        ArrayList<Product> list = new ArrayList<>();
        String sql = "SELECT ProductID, Name, Price, CategoryID, SupplierID FROM Products";
        try (Connection con = DBConnection.connect();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Product(
                    rs.getInt("ProductID"),
                    rs.getString("Name"),
                    rs.getDouble("Price"),
                    rs.getInt("CategoryID"),
                    rs.getInt("SupplierID")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static void updateProduct(int productID, String name,
                                     double price, int categoryID, int supplierID) {
        String sql = "UPDATE Products SET Name=?, Price=?, CategoryID=?, SupplierID=? WHERE ProductID=?";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, categoryID);
            ps.setInt(4, supplierID);
            ps.setInt(5, productID);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

  // delete
    public static void deleteProduct(int productID) {
        String sql = "DELETE FROM Products WHERE ProductID=?";
        try (Connection con = DBConnection.connect();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productID);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
