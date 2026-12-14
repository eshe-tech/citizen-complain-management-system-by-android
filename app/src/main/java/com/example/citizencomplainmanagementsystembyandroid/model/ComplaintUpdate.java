package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class ComplaintUpdate {
    @SerializedName("update_id")
    private String updateId;

    @SerializedName("author_name")
    private String authorName;

    @SerializedName("update_text")
    private String updateText;

    @SerializedName("is_internal")
    private int isInternal;

    @SerializedName("created_at")
    private String createdAt;

    public ComplaintUpdate() {}

    public String getUpdateId() { return updateId; }
    public String getAuthorName() { return authorName; }
    public String getUpdateText() { return updateText; }
    public boolean isInternal() { return isInternal == 1; }
    public String getCreatedAt() { return createdAt; }
}
