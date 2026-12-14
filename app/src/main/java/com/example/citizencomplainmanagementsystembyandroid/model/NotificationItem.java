package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class NotificationItem {
    @SerializedName("notification_id")
    private String notificationId;

    @SerializedName("title")
    private String title;

    @SerializedName("message")
    private String message;

    @SerializedName("is_read")
    private int isRead;

    @SerializedName("created_at")
    private String createdAt;

    public NotificationItem() {}

    public String getNotificationId() { return notificationId; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public boolean isRead() { return isRead == 1; }
    public void setRead(boolean read) { this.isRead = read ? 1 : 0; }
    public String getCreatedAt() { return createdAt; }
}
