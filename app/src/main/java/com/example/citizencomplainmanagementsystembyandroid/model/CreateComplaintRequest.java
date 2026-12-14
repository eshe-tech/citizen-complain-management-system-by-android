package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class CreateComplaintRequest {
    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("priority")
    private String priority;

    @SerializedName("target_office")
    private String targetOffice;

    @SerializedName("location_text")
    private String locationText;

    @SerializedName("is_anonymous")
    private int isAnonymous;

    @SerializedName("contact_preference")
    private String contactPreference;

    public CreateComplaintRequest(String title, String description, String categoryId,
                                  String priority, String targetOffice, String locationText,
                                  boolean isAnonymous, String contactPreference) {
        this.title = title;
        this.description = description;
        this.categoryId = categoryId;
        this.priority = priority;
        this.targetOffice = targetOffice;
        this.locationText = locationText;
        this.isAnonymous = isAnonymous ? 1 : 0;
        this.contactPreference = contactPreference;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getCategoryId() { return categoryId; }
    public String getPriority() { return priority; }
    public String getTargetOffice() { return targetOffice; }
    public String getLocationText() { return locationText; }
    public boolean isAnonymous() { return isAnonymous == 1; }
    public String getContactPreference() { return contactPreference; }
}
