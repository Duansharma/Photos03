package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents an album which contains photos.
 */
public class Album implements Serializable {
    private static final long serialVersionUID = 1L;
    private String name;
    private List<Photo> photos;
    
    public Album(String name) {
        this.name = name;
        this.photos = new ArrayList<>();
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public List<Photo> getPhotos() {
        return photos;
    }
    
    public void addPhoto(Photo photo) {
        if (!photos.contains(photo)) {
            photos.add(photo);
        }
    }
    
    
    
    public void removePhoto(Photo photo) {
        photos.remove(photo);
    }
    
    /**
     * Returns the earliest photo date in the album.
     * @return the earliest LocalDate, or null if empty.
     */
    public LocalDate getEarliestPhotoDate() {
        LocalDate earliest = null;
        for (Photo p : photos) {
            LocalDate date = p.getPhotoDate();
            if (earliest == null || date.isBefore(earliest)) {
                earliest = date;
            }
        }
        return earliest;
    }
    
    /**
     * Returns the latest photo date in the album.
     * @return the latest LocalDate, or null if empty.
     */
    public LocalDate getLatestPhotoDate() {
        LocalDate latest = null;
        for (Photo p : photos) {
            LocalDate date = p.getPhotoDate();
            if (latest == null || date.isAfter(latest)) {
                latest = date;
            }
        }
        return latest;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
