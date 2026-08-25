package com.example;

import android.app.Activity;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class AppItem implements Serializable {
    private String id;
    private String name;
    private String developer;
    private String category; // "Games", "Apps", "Tools", "Utilities"
    private int iconResId;
    private float rating;
    private String reviewCount;
    private String downloads;
    private String size;
    private String shortDescription;
    private String fullDescription;
    private List<String> features;
    private Class<? extends Activity> targetActivityClass;
    private boolean isFeatured;
    private String version;
    private String updatedDate;
    private String contentRating;

    public AppItem(String id, String name, String developer, String category, int iconResId,
                   float rating, String reviewCount, String downloads, String size,
                   String shortDescription, String fullDescription, List<String> features,
                   Class<? extends Activity> targetActivityClass, boolean isFeatured,
                   String version, String updatedDate, String contentRating) {
        this.id = id;
        this.name = name;
        this.developer = developer;
        this.category = category;
        this.iconResId = iconResId;
        this.rating = rating;
        this.reviewCount = reviewCount;
        this.downloads = downloads;
        this.size = size;
        this.shortDescription = shortDescription;
        this.fullDescription = fullDescription;
        this.features = features != null ? features : new ArrayList<>();
        this.targetActivityClass = targetActivityClass;
        this.isFeatured = isFeatured;
        this.version = version;
        this.updatedDate = updatedDate;
        this.contentRating = contentRating;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDeveloper() { return developer; }
    public String getCategory() { return category; }
    public int getIconResId() { return iconResId; }
    public float getRating() { return rating; }
    public String getReviewCount() { return reviewCount; }
    public String getDownloads() { return downloads; }
    public String getSize() { return size; }
    public String getShortDescription() { return shortDescription; }
    public String getFullDescription() { return fullDescription; }
    public List<String> getFeatures() { return features; }
    public Class<? extends Activity> getTargetActivityClass() { return targetActivityClass; }
    public boolean isFeatured() { return isFeatured; }
    public String getVersion() { return version; }
    public String getUpdatedDate() { return updatedDate; }
    public String getContentRating() { return contentRating; }
}
