import java.util.Optional;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Stage;
import model.DataStore;
import model.User;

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
        
        primaryStage.setOnCloseRequest(event -> {
            Alert confirmExit = new Alert(Alert.AlertType.CONFIRMATION);
            confirmExit.setTitle("Exit Confirmation");
            confirmExit.setHeaderText("Do you want to save before exiting?");
            confirmExit.setContentText("Choose 'Yes' to save, or 'No' to exit without saving.");

            ButtonType yesButton = new ButtonType("Yes");
            ButtonType noButton = new ButtonType("No");

            confirmExit.getButtonTypes().setAll(yesButton, noButton);

            Optional<ButtonType> result = confirmExit.showAndWait();
            if (result.isPresent() && result.get() == yesButton) {
                if (DataStore.getCurrentUser() != null) {
                    DataStore.saveUser(DataStore.getCurrentUser());
                }
            }
            // If user selects "No", just continue closing.
            // No need to call `event.consume()` in either case unless you're cancelling the close.
        });
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}