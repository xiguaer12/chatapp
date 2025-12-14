package com.example.chatapp;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

// Message.java
public class Message {
    private String id;
    private String username;
    private String content;
    private Date timestamp;
    private String type; // "text", "image", "system"等

    public Message() {}

    public Message(String username, String content) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.content = content;
        this.timestamp = new Date();
        this.type = "text";
    }

    public Message(String username, String content, String type) {
        this.id = UUID.randomUUID().toString();
        this.username = username;
        this.content = content;
        this.timestamp = new Date();
        this.type = type;
    }

    // getter和setter方法
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Date getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFormattedTime() {
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss");
        return sdf.format(timestamp);
    }

    public String toJson() {
        return String.format("{\"id\":\"%s\",\"username\":\"%s\",\"content\":\"%s\",\"timestamp\":\"%s\",\"type\":\"%s\"}",
                id, username, content, getFormattedTime(), type);
    }
}