package com.example.myapp;

import android.graphics.Color;
import java.io.Serializable;

public class Note implements Serializable {
    private String id;
    private String title;
    private String content;
    private String category;
    private int color;
    private int textColor;
    private boolean isPinned;
    private boolean isLocked;
    private long timestamp;
    private String pdfUri;

    public Note(String id, String title, String content, String category, int color, int textColor, boolean isPinned, boolean isLocked, long timestamp, String pdfUri) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.category = category;
        this.color = color;
        this.textColor = textColor;
        this.isPinned = isPinned;
        this.isLocked = isLocked;
        this.timestamp = timestamp;
        this.pdfUri = pdfUri;
    }

    // Getters and Setters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getColor() { return color; }
    public void setColor(int color) { this.color = color; }
    public int getTextColor() { return textColor != 0 ? textColor : Color.BLACK; }
    public void setTextColor(int textColor) { this.textColor = textColor; }
    public boolean isPinned() { return isPinned; }
    public void setPinned(boolean pinned) { isPinned = pinned; }
    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }
    public long getTimestamp() { return timestamp; }
    public String getPdfUri() { return pdfUri; }
    public void setPdfUri(String pdfUri) { this.pdfUri = pdfUri; }
}