package com.example.citizencomplainmanagementsystembyandroid.model;

import com.google.gson.annotations.SerializedName;

public class Category {
    @SerializedName("category_id")
    private String categoryId;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("sla_hours")
    private int slaHours;

    public Category() {}

    public Category(String categoryId, String name, String description, int slaHours) {
        this.categoryId = categoryId;
        this.name = name;
        this.description = description;
        this.slaHours = slaHours;
    }

    public String getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getSlaHours() { return slaHours; }

    @Override
    public String toString() {
        return name;
    }
}
