package controller;

import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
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
import model.User;
import model.DataStore;

import java.io.File;
import java.util.Optional;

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

        String captionText = (photo.getCaption() == null || photo.getCaption().isEmpty())
                ? "(No caption)" : photo.getCaption();
        Label captionLabel = new Label(captionText);
        captionLabel.setWrapText(true);
        captionLabel.setMaxWidth(150);
        captionLabel.setStyle("-fx-font-size: 11; -fx-text-alignment: center;");

        // Add image and caption to VBox
        VBox vBox = new VBox(imageView, captionLabel);
        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-border-color: gray; -fx-padding: 5;");
        vBox.setSpacing(5); // Spacing between image and caption        vBox.setAlignment(Pos.CENTER);
        vBox.setStyle("-fx-border-color: gray; -fx-padding: 5;");

        // Handle selection and double-click for viewing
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

            // Create a new pop-out window
            Stage photoStage = new Stage();
            photoStage.setTitle("Photo Viewer");
            photoStage.setScene(new Scene(root));
            photoStage.initOwner(photoFlowPane.getScene().getWindow()); // Optional: set owner for modality

            photoStage.show(); // Display the new window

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
            // Check for duplicate file in the current album
            boolean exists = currentAlbum.getPhotos().stream()
                    .anyMatch(photo -> photo.getFilePath().equals(filePath));
            if (exists) {
                showAlert("This photo is already in the album.");
                return;
            }

            Photo newPhoto = new Photo(filePath);
            currentAlbum.addPhoto(newPhoto);
            refreshPhotoGrid();

            // Also add to "All Photos" album if this is not the "All Photos" album.
            if (!currentAlbum.getName().equalsIgnoreCase("All Photos")) {
                User user = DataStore.getCurrentUser();
                Album allPhotosAlbum = user.getAlbums().stream()
                        .filter(album -> album.getName().equalsIgnoreCase("All Photos"))
                        .findFirst().orElse(null);
                if (allPhotosAlbum != null) {
                    boolean existsInAll = allPhotosAlbum.getPhotos().stream()
                            .anyMatch(photo -> photo.getFilePath().equals(filePath));
                    if (!existsInAll) {
                        allPhotosAlbum.addPhoto(newPhoto);
                    }
                }
            }
        }
    }

    @FXML
    public void handleRemovePhoto(ActionEvent event) {
        // This button still removes the photo from the current album only.
        // Do not allow removal from the "All Photos" album using this function.
        if (currentAlbum.getName().equalsIgnoreCase("All Photos")) {
            showAlert("Use the Delete Photo function to remove a photo completely.");
            return;
        }
        if (selectedPhotoIndex >= 0 && selectedPhotoIndex < currentAlbum.getPhotos().size()) {
            currentAlbum.removePhoto(currentAlbum.getPhotos().get(selectedPhotoIndex));
            selectedPhotoIndex = -1;
            refreshPhotoGrid();
        } else {
            showAlert("Please select a photo to remove from this album.");
        }
    }

    /**
     * Completely deletes the selected photo from the system,
     * i.e. from all albums of the current user.
     */
    @FXML
    public void handleDeletePhoto(ActionEvent event) {
        if (selectedPhotoIndex < 0 || selectedPhotoIndex >= currentAlbum.getPhotos().size()) {
            showAlert("Please select a photo to delete completely.");
            return;
        }
        Photo photoToDelete = currentAlbum.getPhotos().get(selectedPhotoIndex);
        // Confirm deletion
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Photo");
        confirmAlert.setHeaderText("Are you sure you want to delete this photo completely?");
        confirmAlert.setContentText("This will remove the photo from ALL albums, including 'All Photos'.");
        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Remove from every album of the current user.
            User user = DataStore.getCurrentUser();
            user.getAlbums().forEach(album -> album.getPhotos().removeIf(
                    photo -> photo.getFilePath().equals(photoToDelete.getFilePath())
            ));
            selectedPhotoIndex = -1;
            refreshPhotoGrid();
            showAlert("Photo deleted completely.");
        }
    }

    @FXML
    public void handleViewPhoto(ActionEvent event) {
        showAlert("Select a photo thumbnail (double-click) to view it.");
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
