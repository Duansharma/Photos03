package controller;

import java.io.File;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.User;
import model.Album;
import model.DataStore;
import model.Photo;

/**
 * Handles user login.
 */
public class LoginController {
    @FXML private TextField usernameField;
    
    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();

        if (username.equals("admin")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Admin.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (Exception e) {
                showAlert("Error loading admin view.");
                e.printStackTrace();
            }
            return;
        }

        User user = DataStore.loadUser(username);

        // Stock user setup
        if (username.equals("stock") && user == null) {
            user = new User("stock");

            Album stockAlbum = new Album("All Photos");

            try {
                for (int i = 1; i <= 5; i++) {
                    // Use relative path to src/resources
                    String filePath = "src/resources/stock/stock" + i + ".jpg";
                    File imageFile = new File(filePath);
                    if (!imageFile.exists()) {
                        System.out.println("Missing file: " + filePath);
                        continue;
                    }

                    Photo photo = new Photo(imageFile.getAbsolutePath());
                    photo.setCaption("Stock Photo " + i);
                    stockAlbum.addPhoto(photo);
                }
            } catch (Exception e) {
                showAlert("Error loading stock photos.");
                e.printStackTrace();
            }

            user.addAlbum(stockAlbum);
            DataStore.saveUser(user);
        }

        if (user == null) {
            user = new User(username);
            DataStore.saveUser(user);
        }

        DataStore.setCurrentUser(user);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error loading main view.");
            e.printStackTrace();
        }
    }


    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
