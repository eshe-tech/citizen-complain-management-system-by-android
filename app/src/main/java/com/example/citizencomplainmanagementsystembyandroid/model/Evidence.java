package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class Evidence {
    @SerializedName("evidence_id")
    private String evidenceId;

    @SerializedName("file_name")
    private String fileName;

    @SerializedName("file_path")
    private String filePath;

    @SerializedName("mime_type")
    private String mimeType;

    @SerializedName("file_size")
    private long fileSize;

    @SerializedName("uploaded_at")
    private String uploadedAt;

    public Evidence() {}

    public String getEvidenceId() { return evidenceId; }
    public String getFileName() { return fileName; }
    public String getFilePath() { return filePath; }
    public String getMimeType() { return mimeType; }
    public long getFileSize() { return fileSize; }
    public String getUploadedAt() { return uploadedAt; }
}
