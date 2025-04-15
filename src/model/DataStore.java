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
     * @param user the User object to save.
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
     * @param username the username to load.
     * @return the User object or null if not found.
     */
    public static User loadUser(String username) {
        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream("data/" + username + ".dat"))) {
            return (User) in.readObject();
        } catch (Exception e) {
            // User data not found or error occurred.
            return null;
        }
    }
}
