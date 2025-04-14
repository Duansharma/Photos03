package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.DataStore;
import model.User;
import java.io.File;
import java.util.Optional;

/**
 * Provides admin functionality to view, create, and delete users.
 */
public class AdminController {
    @FXML private ListView<User> userListView;
    private ObservableList<User> userList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        File dataFolder = new File("data");
        if (!dataFolder.exists() || !dataFolder.isDirectory()) {
            dataFolder.mkdirs();
        }
        File[] files = dataFolder.listFiles((dir, name) -> name.endsWith(".dat"));
        if (files != null) {
            for (File file : files) {
                String username = file.getName().substring(0, file.getName().lastIndexOf(".dat"));
                if (!username.equals("admin")) {  // Optionally, skip admin.
                    User user = DataStore.loadUser(username);
                    if (user != null) {
                        userList.add(user);
                    }
                }
            }
        }
        userListView.setItems(userList);
    }

    @FXML
    public void handleCreateUser(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create User");
        dialog.setHeaderText("Enter new username:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(username -> {
            User user = DataStore.loadUser(username);
            if (user == null) {
                user = new User(username);
                userList.add(user);
                DataStore.saveUser(user);
            } else {
                showAlert("User already exists.");
            }
        });
    }

    @FXML
    public void handleDeleteUser(ActionEvent event) {
        User selected = userListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            userList.remove(selected);
            new File("data/" + selected.getUsername() + ".dat").delete();
        } else {
            showAlert("Please select a user to delete.");
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) userListView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error logging out.");
            e.printStackTrace();
        }
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Admin Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
