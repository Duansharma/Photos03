package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Photo;
import model.Album;
import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Displays a selected photo and allows navigation between images.
 */
public class PhotoViewerController {

    @FXML
    private ImageView photoImageView;

    private Album album;
    private List<Photo> photos;
    private int currentIndex;

    /**
     * Sets the current album and starting index.
     */
    public void setAlbumAndPhotos(Album album, int index) {
        this.album = album;
        this.photos = album.getPhotos();
        this.currentIndex = index;
        showPhoto();
    }

    private void showPhoto() {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo to display.");
            return;
        }
        Photo photo = photos.get(currentIndex);
        File file = new File(photo.getFilePath());
        if (!file.exists()) {
            showAlert("Photo file not found:\n" + photo.getFilePath());
            return;
        }
        Image image = new Image(file.toURI().toString());
        photoImageView.setImage(image);
    }

    @FXML
    public void handlePrevious(ActionEvent event) {
        if (currentIndex > 0) {
            currentIndex--;
            showPhoto();
        } else {
            showAlert("This is the first photo.");
        }
    }

    @FXML
    public void handleNext(ActionEvent event) {
        if (currentIndex < photos.size() - 1) {
            currentIndex++;
            showPhoto();
        } else {
            showAlert("This is the last photo.");
        }
    }

    /**
     * Allows the user to add or select a tag for the current photo.
     */
    @FXML
    public void handleMakeTag(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }
        Photo currentPhoto = photos.get(currentIndex);
        
        // First, prompt for tag key
        TextInputDialog keyDialog = new TextInputDialog();
        keyDialog.setTitle("Add Tag");
        keyDialog.setHeaderText("Enter Tag Key:");
        keyDialog.setContentText("Key:");
        Optional<String> keyResult = keyDialog.showAndWait();
        if (!keyResult.isPresent() || keyResult.get().trim().isEmpty()) {
            showAlert("Tag key cannot be empty.");
            return;
        }
        String tagKey = keyResult.get().trim();
        
        // Then prompt for tag value
        TextInputDialog valueDialog = new TextInputDialog();
        valueDialog.setTitle("Add Tag");
        valueDialog.setHeaderText("Enter Tag Value:");
        valueDialog.setContentText("Value:");
        Optional<String> valueResult = valueDialog.showAndWait();
        if (!valueResult.isPresent() || valueResult.get().trim().isEmpty()) {
            showAlert("Tag value cannot be empty.");
            return;
        }
        String tagValue = valueResult.get().trim();
        
        // Add the tag to the current photo.
        currentPhoto.addTag(tagKey, tagValue);
        showAlert("Tag added: " + tagKey + " = " + tagValue);
    }
    
    @FXML
    public void handleSetCaption(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }
        Photo currentPhoto = photos.get(currentIndex);
        TextInputDialog dialog = new TextInputDialog(currentPhoto.getCaption());
        dialog.setTitle("Set Caption");
        dialog.setHeaderText("Enter a caption for the photo:");
        dialog.setContentText("Caption:");
        dialog.showAndWait().ifPresent(caption -> {
            currentPhoto.setCaption(caption);
            showAlert("Caption updated.");
            refreshAlbumView();
        });
    }
    
    private void refreshAlbumView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Album.fxml"));
            Parent root = loader.load();
            AlbumController controller = loader.getController();
            controller.setCurrentAlbum(album);
            Stage stage = (Stage) photoImageView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to refresh album view.");
        }
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Album.fxml"));
            Parent root = loader.load();
            AlbumController albumController = loader.getController();
            albumController.setCurrentAlbum(album);
            Stage stage = (Stage) photoImageView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Photo Viewer");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
