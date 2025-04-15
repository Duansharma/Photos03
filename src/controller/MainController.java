package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import model.Album;
import model.DataStore;
import model.Photo;
import model.User;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Controls the main view for a logged-in user by displaying albums as thumbnails.
 */
public class MainController {

    @FXML private FlowPane albumFlowPane;

    @FXML
    public void initialize() {
        User user = DataStore.getCurrentUser();
        List<Album> albums = user.getAlbums();
        albumFlowPane.getChildren().clear();
        for (Album album : albums) {
            albumFlowPane.getChildren().add(createAlbumThumbnail(album));
        }
    }

    /**
     * Creates a VBox node representing an album thumbnail.
     *
     * @param album The album to represent.
     * @return A VBox containing the album's thumbnail and name.
     */
    private VBox createAlbumThumbnail(Album album) {
        ImageView imageView = new ImageView();
        imageView.setFitWidth(150);
        imageView.setFitHeight(100);
        imageView.setPreserveRatio(true);

        // Use the first photo as thumbnail if available; otherwise, use a placeholder.
        if (!album.getPhotos().isEmpty()) {
            File imgFile = new File(album.getPhotos().get(0).getFilePath());
            if (imgFile.exists()) {
                Image image = new Image(imgFile.toURI().toString(), 150, 100, true, true);
                imageView.setImage(image);
            }
        } else {
            // Use a placeholder image. (Make sure "placeholder.png" is in the appropriate location.)
            imageView.setImage(new Image("file:placeholder.png", 150, 100, true, true));
        }

        Label nameLabel = new Label(album.getName());
        VBox vBox = new VBox(imageView, nameLabel);
        vBox.setAlignment(Pos.CENTER);
        vBox.setSpacing(5);
        vBox.setStyle("-fx-border-color: black; -fx-padding: 5;");
        // Add a click handler to open the album.
        vBox.setOnMouseClicked((MouseEvent event) -> {
            if (event.getClickCount() == 2) {
                openAlbum(album);
            } else {
            	if(event.getClickCount() == 1) {
            		selectedAlbum = album;
            	}
            	}
            }
        );
        return vBox;
    }
    
    private VBox selectedAlbumVBox = null; // Add at class level to track selection
    private Album selectedAlbum = null;

    private void selectAlbum(VBox vBox, Album album) {
        if (selectedAlbumVBox != null) {
            selectedAlbumVBox.setStyle("-fx-border-color: black; -fx-padding: 5;");
        }
        selectedAlbumVBox = vBox;
        selectedAlbum = album;
        vBox.setStyle("-fx-border-color: blue; -fx-padding: 5;");
    }

    /**
     * Opens the album view for the selected album.
     *
     * @param album The album to open.
     */
    private void openAlbum(Album album) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Album.fxml"));
            Parent root = loader.load();
            AlbumController albumController = loader.getController();
            albumController.setCurrentAlbum(album);
            Stage stage = (Stage) albumFlowPane.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error opening album.");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        DataStore.saveUser(DataStore.getCurrentUser());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Login.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) albumFlowPane.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error logging out.");
            e.printStackTrace();
        }
    }

    @FXML
    public void handleQuit(ActionEvent event) {
        DataStore.saveUser(DataStore.getCurrentUser());
        Stage stage = (Stage) albumFlowPane.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void handleCreateAlbum(ActionEvent event) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Empty Album");
        dialog.setHeaderText("Enter new album name:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Album newAlbum = new Album(name);
            DataStore.getCurrentUser().addAlbum(newAlbum);
            showAlert("New album created successfully.");
        });
        initialize();
    }

    @FXML
    public void handleDeleteAlbum(ActionEvent event) {
        if (selectedAlbum == null) {
            showAlert("Please select an album to delete.");
            return;
        }
        
        if (selectedAlbum.getName().equals("All Photos")) {
        	showAlert("Cannot to delete All Photos album.");
        	return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Delete Album");
        confirm.setHeaderText("Are you sure you want to delete the album: " + selectedAlbum.getName() + "?");
        Optional<javafx.scene.control.ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == javafx.scene.control.ButtonType.OK) {
            User user = DataStore.getCurrentUser();
            user.getAlbums().remove(selectedAlbum); // Remove the album
            DataStore.saveUser(user);               // Save changes
            selectedAlbum = null;
            selectedAlbumVBox = null;
            initialize();                           // Refresh album thumbnails
        }
    }

    @FXML
    public void handleRenameAlbum(ActionEvent event) {
        if (selectedAlbum == null) {
            showAlert("Please select an album to rename.");
            return;
        }

        TextInputDialog dialog = new TextInputDialog(selectedAlbum.getName());
        dialog.setTitle("Rename Album");
        dialog.setHeaderText("Enter new name for the album:");
        dialog.setContentText("New name:");

        dialog.showAndWait().ifPresent(newName -> {
            if (newName.trim().isEmpty()) {
                showAlert("Album name cannot be empty.");
                return;
            }
            selectedAlbum.setName(newName.trim());
            initialize();
        });
    }

    @FXML
    public void handleSearchPhotos(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Search.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) albumFlowPane.getScene().getWindow();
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
