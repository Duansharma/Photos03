package model;

import java.io.*;

/**
 * DataStore handles saving and loading user data using Java serialization.
 */
public class DataStore {
    private static User currentUser;
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    /**
     * Saves the given user's data to the data folder.
     */
    public static void saveUser(User user) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream("data/" + user.getUsername() + ".dat"))) {
            out.writeObject(user);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    /**
     * Loads a user's data from the data folder.
     * If the username is "stock" and no file exists, create a new stock user,
     * and add the first five stock flower images from "data/stock/".
     */
    public static User loadUser(String username) {
        File userFile = new File("data/" + username + ".dat");
        User user = null;
        if (userFile.exists()) {
            try (ObjectInputStream in = new ObjectInputStream(
                    new FileInputStream(userFile))) {
                user = (User) in.readObject();
            } catch (Exception e) {
                // e.printStackTrace();
                user = null;
            }
        }
        // If no user exists and username is "stock", create and populate with stock photos.
        if (user == null && username.equalsIgnoreCase("stock")) {
            user = new User("stock");
            // Assume stock images are in the "data/stock/" directory.
            String[] stockPhotos = {"data/stock/flower1.jpg", 
                                    "data/stock/flower2.jpg", 
                                    "data/stock/flower3.jpg", 
                                    "data/stock/flower4.jpg", 
                                    "data/stock/flower5.jpg"};
            // Add each stock photo to the "All Photos" album.
            Album allPhotos = user.getAlbums().stream()
                    .filter(album -> album.getName().equalsIgnoreCase("All Photos"))
                    .findFirst().orElse(null);
            if (allPhotos != null) {
                for (String path : stockPhotos) {
                    Photo photo = new Photo(path);
                    allPhotos.addPhoto(photo);
                }
            }
            // Save the newly created stock user.
            saveUser(user);
        }
        return user;
    }
}
