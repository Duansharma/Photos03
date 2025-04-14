package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Photo;
import model.Album;
import java.io.File;
import java.util.List;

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
     * @param album the album of photos
     * @param index starting index of the selected photo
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
    
    public void handleMakeTag(ActionEvent event) {
    	//pass;
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Photo Viewer");
        alert.setContentText(message);
        alert.showAndWait();
    }
}
