package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user with a username and a collection of albums.
 * Every user is given an “All Photos” album which acts as a master list.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private List<Album> albums;
    
    public User(String username) {
        this.username = username;
        this.albums = new ArrayList<>();
        // Create the special "All Photos" album.
        this.albums.add(new Album("All Photos"));
    }
    
    public String getUsername() {
        return username;
    }
    
    public List<Album> getAlbums() {
        return albums;
    }
    
    public void addAlbum(Album album) {
        // Prevent creating another "All Photos" album.
        if (album.getName().equalsIgnoreCase("All Photos")) {
            return;
        }
        albums.add(album);
    }
    
    public void removeAlbum(Album album) {
        // Prevent deletion of the "All Photos" album.
        if (album.getName().equalsIgnoreCase("All Photos")) {
            return;
        }
        albums.remove(album);
    }
    
    @Override
    public String toString() {
        return username;
    }
}
