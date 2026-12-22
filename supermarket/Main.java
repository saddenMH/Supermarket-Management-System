package supermarket;

import java.sql.Connection;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Dashboard dashboard = new Dashboard();
        Scene scene = new Scene(dashboard.getRoot(), 1300, 750);

        stage.setScene(scene);
        stage.setTitle("Nishan Supermarket");
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
    
        launch(args);
        
        Connection con = DBConnection.connect();
        if (con != null) {
            System.out.println("✅ Connected successfully!");
        } else {
            System.out.println("❌ Connection failed.");
        }
    }
}
