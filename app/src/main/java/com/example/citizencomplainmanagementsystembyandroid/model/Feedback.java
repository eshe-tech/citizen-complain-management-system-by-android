package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class Feedback {
    @SerializedName("feedback_id")
    private String feedbackId;

    @SerializedName("rating")
    private int rating;

    @SerializedName("satisfaction_level")
    private String satisfactionLevel;

    @SerializedName("comments")
    private String comments;

    @SerializedName("created_at")
    private String createdAt;

    public Feedback() {}

    public Feedback(int rating, String satisfactionLevel, String comments) {
        this.rating = rating;
        this.satisfactionLevel = satisfactionLevel;
        this.comments = comments;
    }

    public String getFeedbackId() { return feedbackId; }
    public int getRating() { return rating; }
    public String getSatisfactionLevel() { return satisfactionLevel; }
    public String getComments() { return comments; }
    public String getCreatedAt() { return createdAt; }
}
