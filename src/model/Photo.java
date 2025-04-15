package model;

import java.io.File;
import java.io.Serializable;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Represents a photo with its file path, caption, date, and tags.
 */
public class Photo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String filePath;
    private String caption;
    private LocalDate photoDate;
    // Map for tags: key -> value.
    private Map<String, String> tags;

    
    public Photo(String filePath) {
        this.filePath = filePath;
        this.caption = "";
        this.tags = new HashMap<>();

        
        // Use the file's last modified date as the photo date.
        File file = new File(filePath);
        if (file.exists()) {
            long lastModified = file.lastModified();
            this.photoDate = new Date(lastModified).toInstant()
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
    
    public Map<String, String> getTags() {
        return tags;
    }

    public void addTag(String key, String value) {
        tags.put(key, value); // Simple key-value store; keys must be unique.
    }


    public void removeTag(String key, String value) {
        if (tags.containsKey(key) && tags.get(key).equals(value)) {
            tags.remove(key);
        }
    }


    
    @Override
    public String toString() {
        // Return only the file name for display.
        return filePath.substring(filePath.lastIndexOf(File.separator) + 1);
    }
}
