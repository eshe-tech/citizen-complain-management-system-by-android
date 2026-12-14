package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Complaint {
    @SerializedName("complaint_id")
    private String complaintId;

    @SerializedName("reference_code")
    private String referenceCode;

    @SerializedName("citizen_user_id")
    private String citizenUserId;

    @SerializedName("citizen_name")
    private String citizenName;

    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("category_name")
    private String categoryName;

    @SerializedName("title")
    private String title;

    @SerializedName("description")
    private String description;

    @SerializedName("priority")
    private String priority;

    @SerializedName("status")
    private String status;

    @SerializedName("target_office")
    private String targetOffice;

    @SerializedName("location_text")
    private String locationText;

    @SerializedName("is_anonymous")
    private int isAnonymous;

    @SerializedName("contact_preference")
    private String contactPreference;

    @SerializedName("submitted_at")
    private String submittedAt;

    @SerializedName("closed_at")
    private String closedAt;

    @SerializedName("assignments")
    private List<Assignment> assignments;

    @SerializedName("status_history")
    private List<StatusHistory> statusHistory;

    @SerializedName("evidence")
    private List<Evidence> evidence;

    @SerializedName("updates")
    private List<ComplaintUpdate> updates;

    @SerializedName("feedback")
    private Feedback feedback;

    public Complaint() {}

    public String getComplaintId() { return complaintId; }
    public String getReferenceCode() { return referenceCode; }
    public String getCitizenUserId() { return citizenUserId; }
    public String getCitizenName() { return citizenName; }
    public String getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getPriority() { return priority; }
    public String getStatus() { return status; }
    public String getTargetOffice() { return targetOffice; }
    public String getLocationText() { return locationText; }
    public boolean isAnonymous() { return isAnonymous == 1; }
    public String getContactPreference() { return contactPreference; }
    public String getSubmittedAt() { return submittedAt; }
    public String getClosedAt() { return closedAt; }
    public List<Assignment> getAssignments() { return assignments; }
    public List<StatusHistory> getStatusHistory() { return statusHistory; }
    public List<Evidence> getEvidence() { return evidence; }
    public List<ComplaintUpdate> getUpdates() { return updates; }
    public Feedback getFeedback() { return feedback; }
}
