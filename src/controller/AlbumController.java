package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ListView;
import javafx.stage.FileChooser;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Album;
import model.Photo;

import java.io.File;

/**
 * Manages the view and operations for a single album.
 */
public class AlbumController {
    @FXML private ListView<Photo> photoListView;
    private Album currentAlbum;
    private ObservableList<Photo> photoList;
    
    public void setCurrentAlbum(Album album) {
        this.currentAlbum = album;
        photoList = FXCollections.observableArrayList(currentAlbum.getPhotos());
        photoListView.setItems(photoList);
    }
    
    @FXML
    public void handleAddPhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Photo");
        // Filter for common image types.
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.png", "*.gif", "*.bmp");
        fileChooser.getExtensionFilters().add(extFilter);
        
        File file = fileChooser.showOpenDialog(photoListView.getScene().getWindow());
        if (file != null) {
            Photo newPhoto = new Photo(file.getAbsolutePath());
            currentAlbum.addPhoto(newPhoto);
            photoList.add(newPhoto);
        }
    }
    
    @FXML
    public void handleRemovePhoto(ActionEvent event) {
        Photo selected = photoListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            currentAlbum.removePhoto(selected);
            photoList.remove(selected);
        } else {
            showAlert("Please select a photo to remove.");
        }
    }
    
    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) photoListView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error returning to main view.");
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