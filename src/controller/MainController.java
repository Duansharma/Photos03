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
import model.Album;
import model.DataStore;
import model.User;

import java.util.Optional;

/**
 * Controls the main view for a logged-in user.
 */
public class MainController {
    @FXML private ListView<Album> albumListView;
    private ObservableList<Album> albumList;
    
    @FXML
    public void initialize() {
        User user = DataStore.getCurrentUser();
        albumList = FXCollections.observableArrayList(user.getAlbums());
        albumListView.setItems(albumList);
    }
    
    @FXML
    public void handleLogout(ActionEvent event) {
        DataStore.saveUser(DataStore.getCurrentUser());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) albumListView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error logging out.");
            e.printStackTrace();
        }
    }
    
    @FXML
    public void handleQuit(ActionEvent event) {
        DataStore.saveUser(DataStore.getCurrentUser());
        Stage stage = (Stage) albumListView.getScene().getWindow();
        stage.close();
    }
    
    @FXML
    public void handleCreateAlbum(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create Album");
        dialog.setHeaderText("Enter new album name:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Album newAlbum = new Album(name);
            DataStore.getCurrentUser().addAlbum(newAlbum);
            albumList.add(newAlbum);
        });
    }
    
    @FXML
    public void handleDeleteAlbum(ActionEvent event) {
        Album selected = albumListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            DataStore.getCurrentUser().removeAlbum(selected);
            albumList.remove(selected);
        } else {
            showAlert("Please select an album to delete.");
        }
    }
    
    @FXML
    public void handleRenameAlbum(ActionEvent event) {
        Album selected = albumListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            TextInputDialog dialog = new TextInputDialog(selected.getName());
            dialog.setTitle("Rename Album");
            dialog.setHeaderText("Enter new album name:");
            Optional<String> result = dialog.showAndWait();
            result.ifPresent(newName -> {
                selected.setName(newName);
                albumListView.refresh();
            });
        } else {
            showAlert("Please select an album to rename.");
        }
    }
    
    @FXML
    public void handleOpenAlbum(ActionEvent event) {
        Album selected = albumListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Album.fxml"));
                Parent root = loader.load();
                AlbumController albumController = loader.getController();
                albumController.setCurrentAlbum(selected);
                Stage stage = (Stage) albumListView.getScene().getWindow();
                stage.setScene(new Scene(root));
            } catch (Exception e) {
                showAlert("Error opening album.");
                e.printStackTrace();
            }
        } else {
            showAlert("Please select an album to open.");
        }
    }
    
    @FXML
    public void handleSearchPhotos(ActionEvent event) {
        // Open the search view.
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Search.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) albumListView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch(Exception e) {
            showAlert("Error opening search view.");
            e.printStackTrace();
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}