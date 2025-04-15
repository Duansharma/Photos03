package model;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Represents a photo with its file path, caption, date, and tags.
 */
public class Photo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String filePath;
    private String caption;
    private LocalDate photoDate;
    // Store tags as a mapping from key to a set of values.
    private Map<String, Set<String>> tags;

    public Photo(String filePath) {
        this.filePath = filePath;
        this.caption = "";
        this.tags = new HashMap<>();
        // Use the file's last modified date as the photo date.
        File file = new File(filePath);
        if (file.exists()) {
            long lastModified = file.lastModified();
            this.photoDate = new Date(lastModified)
                                  .toInstant()
                                  .atZone(ZoneId.systemDefault())
                                  .toLocalDate();
        } else {
            this.photoDate = LocalDate.now();
        }
    }
    
    public String getFilePath() {
        return filePath;
    }
    
    public String getCaption() {
        return caption;
    }
    
    public void setCaption(String caption) {
        this.caption = caption;
    }
    
    public LocalDate getPhotoDate() {
        return photoDate;
    }
    
    public Map<String, Set<String>> getTags() {
        return tags;
    }
    
    /**
     * Adds a tag (key-value pair) to the photo.
     * If the key already exists, the value is added if not duplicate.
     * Otherwise, a new set is created.
     */
    public void addTag(String key, String value) {
        if (key == null || value == null || key.trim().isEmpty() || value.trim().isEmpty())
            return;
        key = key.trim();
        value = value.trim();
        tags.putIfAbsent(key, new HashSet<>());
        tags.get(key).add(value);
    }
    
    /**
     * Removes a specific tag value for the given key.
     */
    public void removeTag(String key, String value) {
        if (tags.containsKey(key)) {
            tags.get(key).remove(value);
            if (tags.get(key).isEmpty()) {
                tags.remove(key);
            }
        }
    }
    
    @Override
    public String toString() {
        // Return the file name only for display.
        return filePath.substring(filePath.lastIndexOf(File.separator) + 1);
    }
}
