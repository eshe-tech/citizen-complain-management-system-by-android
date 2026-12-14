package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class DashboardStats {
    @SerializedName("total_complaints")
    private int totalComplaints;

    @SerializedName("pending_review")
    private int pendingReview;

    @SerializedName("in_progress")
    private int inProgress;

    @SerializedName("resolved")
    private int resolved;

    @SerializedName("rejected")
    private int rejected;

    @SerializedName("overdue")
    private int overdue;

    @SerializedName("avg_rating")
    private double avgRating;

    public DashboardStats() {}

    public int getTotalComplaints() { return totalComplaints; }
    public int getPendingReview() { return pendingReview; }
    public int getInProgress() { return inProgress; }
    public int getResolved() { return resolved; }
    public int getRejected() { return rejected; }
    public int getOverdue() { return overdue; }
    public double getAvgRating() { return avgRating; }
}
