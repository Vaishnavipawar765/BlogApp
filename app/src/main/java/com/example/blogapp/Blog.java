package com.example.blogapp;




import java.io.Serializable;

public class Blog implements Serializable {
    private String id;         // Firestore document ID
    private String title;
    private String content;
    private String author;
    private String role;
    private String date;
    private String imageUrl;
    private String userId;     // UID of the blog creator

    public Blog() {
        // Required empty constructor for Firestore
    }

    public Blog(String title, String content, String author, String date, String imageUrl, String userId) {
        this.title = title;
        this.content = content;
        this.author = author;
        this.date = date;
        this.imageUrl = imageUrl;
        this.userId = userId;
    }

    // --- Getters ---
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getAuthor() { return author; }
    public String getDate() { return date; }
    public String getImageUrl() { return imageUrl; }
    public String getUserId() { return userId; }
    public String getRole() { return role; }

    // --- Setters ---
    public void setId(String id) { this.id = id; }
    public void setTitle(String title) { this.title = title; }
    public void setContent(String content) { this.content = content; }
    public void setAuthor(String author) { this.author = author; }
    public void setDate(String date) { this.date = date; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setRole(String role) { this.role = role; }
}
