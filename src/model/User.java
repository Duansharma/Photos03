package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a user with a username and a collection of albums.
 */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username;
    private List<Album> albums;
    
    public User(String username) {
        this.username = username;
        this.albums = new ArrayList<>();
        // Automatically create a default album.
        this.albums.add(new Album("Default Album"));
    }
    
    public String getUsername() {
        return username;
    }
    
    public List<Album> getAlbums() {
        return albums;
    }
    
    public void addAlbum(Album album) {
        albums.add(album);
    }
    
    public void removeAlbum(Album album) {
        albums.remove(album);
    }
    
    @Override
    public String toString() {
        return username;
    }
}
