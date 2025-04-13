import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main application entry point.
 */
public class Photos extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Load the login view at startup.
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
        primaryStage.setTitle("Photo Management App");
        primaryStage.setScene(new Scene(loader.load()));
        primaryStage.show();
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}