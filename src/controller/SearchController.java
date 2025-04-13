package controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import model.Album;
import model.DataStore;
import model.Photo;
import model.User;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Handles search operations for photos by date range or tags.
 */
public class SearchController {
    @FXML private DatePicker startDatePicker;
    @FXML private DatePicker endDatePicker;
    @FXML private TextField tag1Field;
    @FXML private TextField tag2Field;
    @FXML private RadioButton andRadio;
    @FXML private RadioButton orRadio;
    @FXML private ListView<Photo> searchResultListView;
    
    private ObservableList<Photo> searchResults = FXCollections.observableArrayList();
    
    /**
     * Searches for photos across all albums of the current user by date range.
     */
    @FXML
    public void handleSearchByDate(ActionEvent event) {
        LocalDate start = startDatePicker.getValue();
        LocalDate end = endDatePicker.getValue();
        if (start == null || end == null || start.isAfter(end)) {
            showAlert("Please select a valid date range.");
            return;
        }
        User user = DataStore.getCurrentUser();
        Set<Photo> results = new HashSet<>();
        for (Album album : user.getAlbums()) {
            for (Photo photo : album.getPhotos()) {
                LocalDate photoDate = photo.getPhotoDate();
                if ((photoDate.isEqual(start) || photoDate.isAfter(start)) &&
                    (photoDate.isEqual(end) || photoDate.isBefore(end))) {
                    results.add(photo);
                }
            }
        }
        searchResults.setAll(results);
        searchResultListView.setItems(searchResults);
    }
    
    /**
     * Searches for photos by tag criteria. Expects input in key=value format.
     */
    @FXML
    public void handleSearchByTag(ActionEvent event) {
        String tag1Input = tag1Field.getText().trim();
        String tag2Input = tag2Field.getText().trim();
        
        if (tag1Input.isEmpty()) {
            showAlert("At least one tag (key=value) is required.");
            return;
        }
        
        String[] tag1Parts = tag1Input.split("=");
        if (tag1Parts.length != 2) {
            showAlert("Tag1 must be in key=value format.");
            return;
        }
        String tag1Key = tag1Parts[0].trim();
        String tag1Value = tag1Parts[1].trim();
        
        boolean useSecondTag = !tag2Input.isEmpty();
        String tag2Key = "", tag2Value = "";
        if (useSecondTag) {
            String[] tag2Parts = tag2Input.split("=");
            if (tag2Parts.length != 2) {
                showAlert("Tag2 must be in key=value format if provided.");
                return;
            }
            tag2Key = tag2Parts[0].trim();
            tag2Value = tag2Parts[1].trim();
        }
        
        boolean isAnd = andRadio.isSelected(); // If not selected, assume OR.
        
        User user = DataStore.getCurrentUser();
        Set<Photo> results = new HashSet<>();
        
        for (Album album : user.getAlbums()) {
            for (Photo photo : album.getPhotos()) {
                boolean match1 = false, match2 = false;
                if (photo.getTags().containsKey(tag1Key) &&
                    photo.getTags().get(tag1Key).equals(tag1Value)) {
                    match1 = true;
                }
                if (useSecondTag) {
                    if (photo.getTags().containsKey(tag2Key) &&
                        photo.getTags().get(tag2Key).equals(tag2Value)) {
                        match2 = true;
                    }
                }
                
                if (!useSecondTag) {
                    if (match1) results.add(photo);
                } else {
                    if (isAnd && (match1 && match2)) {
                        results.add(photo);
                    } else if (!isAnd && (match1 || match2)) {
                        results.add(photo);
                    }
                }
            }
        }
        searchResults.setAll(results);
        searchResultListView.setItems(searchResults);
    }
    
    /**
     * Creates a new album from the search results.
     */
    @FXML
    public void handleCreateAlbumFromSearch(ActionEvent event) {
        if (searchResults.isEmpty()) {
            showAlert("No photos to create an album from.");
            return;
        }
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Album from Search");
        dialog.setHeaderText("Enter album name for search results:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            Album newAlbum = new Album(name);
            for (Photo photo : searchResults) {
                newAlbum.addPhoto(photo);
            }
            DataStore.getCurrentUser().addAlbum(newAlbum);
            showAlert("New album created successfully.");
        });
    }
    
    @FXML
    public void handleBack(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Main.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) searchResultListView.getScene().getWindow();
            stage.setScene(new Scene(root));
        } catch (Exception e) {
            showAlert("Error returning to main view.");
            e.printStackTrace();
        }
    }
    
    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Search Notification");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
