package com.example.laba9_10.model;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import com.google.gson.annotations.SerializedName;

@Entity(tableName = "recipes")
public class Recipe {

    @PrimaryKey
    @SerializedName("id")
    @ColumnInfo(name = "id")
    private int id;

    @SerializedName("title")
    @ColumnInfo(name = "title")
    private String title;

    @SerializedName("image")
    @ColumnInfo(name = "image_url")
    private String imageUrl;

    @SerializedName("readyInMinutes")
    @ColumnInfo(name = "ready_minutes")
    private int readyInMinutes;

    @SerializedName("servings")
    @ColumnInfo(name = "servings")
    private int servings;

    // Конструктор
    public Recipe(int id, String title, String imageUrl, int readyInMinutes, int servings) {
        this.id = id;
        this.title = title;
        this.imageUrl = imageUrl;
        this.readyInMinutes = readyInMinutes;
        this.servings = servings;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public int getReadyInMinutes() { return readyInMinutes; }
    public void setReadyInMinutes(int readyInMinutes) { this.readyInMinutes = readyInMinutes; }

    public int getServings() { return servings; }
    public void setServings(int servings) { this.servings = servings; }
}