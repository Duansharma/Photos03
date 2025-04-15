package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.event.ActionEvent;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import model.Photo;
import model.User;
import model.Album;
import model.DataStore;
import javafx.scene.control.TextArea;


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
        photoImageView.setX(image.getWidth()+10);
        photoImageView.setY(image.getHeight()+10);
        photoImageView.setImage(image);
    }


    @FXML
    public void handleAddTag(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }

        // Dialog to enter tag key
        TextInputDialog keyDialog = new TextInputDialog();
        keyDialog.setTitle("Add Tag");
        keyDialog.setHeaderText("Enter tag key:");
        keyDialog.setContentText("Key:");
        Optional<String> keyResult = keyDialog.showAndWait();

        if (!keyResult.isPresent() || keyResult.get().trim().isEmpty()) {
            showAlert("Tag key cannot be empty.");
            return;
        }

        String key = keyResult.get().trim();

        // Dialog to enter tag value
        TextInputDialog valueDialog = new TextInputDialog();
        valueDialog.setTitle("Add Tag");
        valueDialog.setHeaderText("Enter tag value:");
        valueDialog.setContentText("Value:");
        Optional<String> valueResult = valueDialog.showAndWait();

        if (!valueResult.isPresent() || valueResult.get().trim().isEmpty()) {
            showAlert("Tag value cannot be empty.");
            return;
        }

        String value = valueResult.get().trim();

        // Add the tag to the current photo
        Photo currentPhoto = photos.get(currentIndex);
        currentPhoto.addTag(key, value);

        showAlert("Tag added: " + key + "=" + value);
    }



    @FXML
    public void handleRemoveTag(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }

        Photo currentPhoto = photos.get(currentIndex);
        if (currentPhoto.getTags().isEmpty()) {
            showAlert("No tags to remove.");
            return;
        }

        // Convert tags to a readable list of key=value strings
        List<String> tagList = currentPhoto.getTags().entrySet().stream()
            .map(entry -> entry.getKey() + "=" + entry.getValue())
            .toList();

        // Show ChoiceDialog for tag selection
        ChoiceDialog<String> dialog = new ChoiceDialog<>(tagList.get(0), tagList);
        dialog.setTitle("Remove Tag");
        dialog.setHeaderText("Select a tag to remove:");
        dialog.setContentText("Tag:");

        dialog.showAndWait().ifPresent(selected -> {
            String[] parts = selected.split("=");
            if (parts.length == 2) {
                String key = parts[0];
                String value = parts[1];
                currentPhoto.removeTag(key, value);
                showAlert("Tag removed: " + key + "=" + value);
            } else {
                showAlert("Invalid tag format selected.");
            }
        });
    }
    
    @FXML
    public void handleShowPhotoInfo(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }

        Photo currentPhoto = photos.get(currentIndex);

        StringBuilder info = new StringBuilder();

        info.append("File Path: ").append(currentPhoto.getFilePath()).append("\n");
        info.append("Caption: ").append(currentPhoto.getCaption().isEmpty() ? "[No Caption]" : currentPhoto.getCaption()).append("\n");
        info.append("Date: ").append(currentPhoto.getPhotoDate()).append("\n");
        info.append("Tags:\n");

        if (currentPhoto.getTags().isEmpty()) {
            info.append("  [No Tags]");
        } else {
            currentPhoto.getTags().forEach((key, value) -> {
                info.append("  ").append(key).append(" = ").append(value).append("\n");
            });
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Photo Information");
        alert.setHeaderText("Details for selected photo:");
        alert.setContentText(info.toString());

        // Make content scrollable if it's too long
        TextArea textArea = new TextArea(info.toString());
        textArea.setEditable(false);
        textArea.setWrapText(true);

        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);
        alert.getDialogPane().setContent(textArea);

        alert.showAndWait();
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
            refreshAlbumView(); // <-- Refresh album view on update
        });
    }
    
    private void refreshAlbumView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Album.fxml"));
            Parent root = loader.load();

            AlbumController controller = loader.getController();
            controller.setCurrentAlbum(album); // Reload the album

            Stage currentStage = (Stage) photoImageView.getScene().getWindow();
            currentStage.setScene(new Scene(root));
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Failed to refresh album view.");
        }
    }



    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Photo Viewer");
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    @FXML
    public void handleAddToAlbum(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }

        // Get the current photo
        Photo currentPhoto = photos.get(currentIndex);

        // Get the current user
        User currentUser = DataStore.getCurrentUser();
        List<Album> albums = currentUser.getAlbums();

        // Create a dialog to allow the user to select an album
        ChoiceDialog<Album> dialog = new ChoiceDialog<>();
        dialog.setTitle("Select Album");
        dialog.setHeaderText("Select an album to add this photo to:");
        dialog.getItems().addAll(albums);
        dialog.setSelectedItem(albums.get(0)); // Set the first album as the default selection

        // Show the dialog and handle the user's selection
        dialog.showAndWait().ifPresent(selectedAlbum -> {
            // Ensure the photo isn't already in the album
            if (!selectedAlbum.getPhotos().contains(currentPhoto)) {
                selectedAlbum.addPhoto(currentPhoto); // Add the photo by reference
                showAlert("Photo successfully added to album: " + selectedAlbum.getName());
            } else {
                showAlert("This photo is already in the selected album.");
            }
        });
    }
    
    @FXML
    public void handleMoveToAlbum(ActionEvent event) {
        if (photos.isEmpty() || currentIndex < 0 || currentIndex >= photos.size()) {
            showAlert("No photo selected.");
            return;
        }

        // Disallow moving from All Photos
        if (album.getName().equalsIgnoreCase("All Photos")) {
            showAlert("You cannot move a photo from the All Photos album.");
            return;
        }

        Photo currentPhoto = photos.get(currentIndex);
        User currentUser = DataStore.getCurrentUser();
        List<Album> albums = currentUser.getAlbums();

        // Filter out the current album from choices
        List<Album> targetAlbums = albums.stream()
            .filter(a -> !a.equals(album))
            .toList();

        if (targetAlbums.isEmpty()) {
            showAlert("No other albums available to move the photo to.");
            return;
        }

        // Let user choose a target album
        ChoiceDialog<Album> dialog = new ChoiceDialog<>(targetAlbums.get(0), targetAlbums);
        dialog.setTitle("Move Photo");
        dialog.setHeaderText("Select an album to move this photo to:");
        dialog.setContentText("Target Album:");

        dialog.showAndWait().ifPresent(targetAlbum -> {
            if (targetAlbum.getPhotos().contains(currentPhoto)) {
                showAlert("Photo already exists in the selected album.");
            } else {
                // Move the photo
                targetAlbum.addPhoto(currentPhoto);
                album.getPhotos().remove(currentPhoto);

                showAlert("Photo moved to album: " + targetAlbum.getName());

                // Refresh photo viewer
                photos = album.getPhotos();
                if (photos.isEmpty()) {
                    handleBack(null); // Return to album view if no photos left
                } else {
                    if (currentIndex >= photos.size()) {
                        currentIndex = photos.size() - 1;
                    }
                    showPhoto();
                }
            }
        });
    }
}
