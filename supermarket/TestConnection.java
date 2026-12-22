package supermarket;

public class TestConnection {
    public static void main(String[] args) {
        var conn = DBConnection.connect();
        if (conn != null) {
            System.out.println("✅ Connected to MySQL successfully!");
        } else {
            System.out.println("❌ Connection failed — check password or JAR file");
        }
    }
}