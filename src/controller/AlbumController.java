package controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import model.Album;
import model.Photo;

import java.io.File;

/**
 * Manages the view and operations for a single album by displaying photos in a grid.
 */
public class AlbumController {

    @FXML private FlowPane photoFlowPane;
    private Album currentAlbum;
    private int selectedPhotoIndex = -1;

    public void setCurrentAlbum(Album album) {
        this.currentAlbum = album;
        refreshPhotoGrid();
    }

    /**
     * Refreshes the FlowPane with the current photos as thumbnails.
     */
    private void refreshPhotoGrid() {
        photoFlowPane.getChildren().clear();
        for (int i = 0; i < currentAlbum.getPhotos().size(); i++) {
            photoFlowPane.getChildren().add(createPhotoThumbnail(currentAlbum.getPhotos().get(i), i));
        }
    }

    /**
     * Creates a VBox node for a single photo thumbnail.
     *
     * @param photo The photo.
     * @param index The index of the photo in the album.
     * @return A VBox containing the photo thumbnail.
     */
    private VBox createPhotoThumbnail(Photo photo, int index) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(150);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);
        File file = new File(photo.getFilePath());
        if (file.exists()) {
            Image image = new Image(file.toURI().toString(), 150, 100, true, true);
            imageView.setImage(image);
        } else {
            imageView.setImage(new Image("file:placeholder.png", 150, 100, true, true));
        }

        VBox vBox = new VBox(imageView);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-border-color: gray; -fx-padding: 5;");

        vBox.setOnMouseClicked((MouseEvent event) -> {
            if (event.getClickCount() == 1) {
                selectedPhotoIndex = index;
            } else if (event.getClickCount() == 2) {
                openPhotoViewer(index);
            }
        });

        return vBox;
    }

    /**
     * Opens the photo viewer scene starting with the selected photo.
     *
     * @param index The index of the selected photo.
     */
    private void openPhotoViewer(int index) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/PhotoViewer.fxml"));
            Parent root = loader.load();
            PhotoViewerController viewerController = loader.getController();
            viewerController.setAlbumAndPhotos(currentAlbum, index);
            Stage stage = (Stage) photoFlowPane.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch(Exception e) {
            showAlert("Error opening photo viewer.");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleAddPhoto(ActionEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Photo");
        FileChooser.ExtensionFilter extFilter = new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.png", "*.gif", "*.bmp");
        fileChooser.getExtensionFilters().add(extFilter);

        File file = fileChooser.showOpenDialog(photoFlowPane.getScene().getWindow());
        if (file != null) {
            String filePath = file.getAbsolutePath();
            // Check for duplicate file path
            boolean exists = currentAlbum.getPhotos().stream()
                .anyMatch(photo -> photo.getFilePath().equals(filePath));

            if (exists) {
                showAlert("This photo is already in the album.");
                return;
            }

            Photo newPhoto = new Photo(filePath);
            currentAlbum.addPhoto(newPhoto);
            FXCollections.observableArrayList().add(newPhoto);
            refreshPhotoGrid();
        }
    }

    @FXML
    public void handleRemovePhoto(ActionEvent event) {
        if (selectedPhotoIndex >= 0 && selectedPhotoIndex < currentAlbum.getPhotos().size()) {
            Photo photoToRemove = currentAlbum.getPhotos().get(selectedPhotoIndex);
            currentAlbum.removePhoto(photoToRemove);
            selectedPhotoIndex = -1;
            refreshPhotoGrid();
        } else {
            showAlert("Please select a photo to remove.");
        }
    }

    @FXML
    public void handleViewPhoto(ActionEvent event) {
        showAlert("Select a photo thumbnail to view.");
    }

    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) photoFlowPane.getScene().getWindow();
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