package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class Assignment {
    @SerializedName("assignment_id")
    private String assignmentId;

    @SerializedName("department_name")
    private String departmentName;

    @SerializedName("officer_name")
    private String officerName;

    @SerializedName("assigned_at")
    private String assignedAt;

    @SerializedName("note")
    private String note;

    public Assignment() {}

    public String getAssignmentId() { return assignmentId; }
    public String getDepartmentName() { return departmentName; }
    public String getOfficerName() { return officerName; }
    public String getAssignedAt() { return assignedAt; }
    public String getNote() { return note; }
}
