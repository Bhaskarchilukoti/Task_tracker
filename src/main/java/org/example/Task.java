package org.example;

import java.time.LocalDateTime;

public class Task {

    private static int count = 1; // static counter for IDs

    private int id;
    private String description;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Default constructor (required for Jackson)
    public Task() {
    }

    public Task(String description) {
        this.id = count++;
        this.description = description;
        this.status = "todo"; // default status
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public static void setCount(int value) {
        count = value;
    }

    public int getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription;
        this.updatedAt = LocalDateTime.now();
    }

    public void setStatus(String status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "ID: " + id +
                " | Description: " + description +
                " | Status: " + status +
                " | Created: " + createdAt +
                " | Updated: " + updatedAt;
    }
}