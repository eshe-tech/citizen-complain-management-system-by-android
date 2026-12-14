package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class StatusHistory {
    @SerializedName("history_id")
    private String historyId;

    @SerializedName("old_status")
    private String oldStatus;

    @SerializedName("new_status")
    private String newStatus;

    @SerializedName("changed_by_name")
    private String changedByName;

    @SerializedName("reason")
    private String reason;

    @SerializedName("changed_at")
    private String changedAt;

    public StatusHistory() {}

    public String getHistoryId() { return historyId; }
    public String getOldStatus() { return oldStatus; }
    public String getNewStatus() { return newStatus; }
    public String getChangedByName() { return changedByName; }
    public String getReason() { return reason; }
    public String getChangedAt() { return changedAt; }
}
