package com.todoapp.domain;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Domain entity representing a Todo item.
 * This is the core business object that encapsulates the state and behavior of a todo.
 */
public class Todo {
    private Long id;
    private String title;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private LocalDateTime updatedAt;

    // Default constructor for frameworks
    public Todo() {}

    // Constructor for creating new todos
    public Todo(String title, String description) {
        this.title = validateTitle(title);
        this.description = description != null ? description : "";
        this.completed = false;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    // Constructor for loading from persistence
    public Todo(Long id, String title, String description, boolean completed, 
                LocalDateTime createdAt, LocalDateTime completedAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = validateTitle(title);
        this.description = description != null ? description : "";
        this.completed = completed;
        this.createdAt = createdAt;
        this.completedAt = completedAt;
        this.updatedAt = updatedAt;
    }

    // Business methods
    public void markAsCompleted() {
        if (!this.completed) {
            this.completed = true;
            this.completedAt = LocalDateTime.now();
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void markAsPending() {
        if (this.completed) {
            this.completed = false;
            this.completedAt = null;
            this.updatedAt = LocalDateTime.now();
        }
    }

    public void toggleCompletion() {
        if (this.completed) {
            markAsPending();
        } else {
            markAsCompleted();
        }
    }

    public void updateTitle(String newTitle) {
        this.title = validateTitle(newTitle);
        this.updatedAt = LocalDateTime.now();
    }

    public void updateDescription(String newDescription) {
        this.description = newDescription != null ? newDescription : "";
        this.updatedAt = LocalDateTime.now();
    }

    public void updateContent(String title, String description) {
        updateTitle(title);
        updateDescription(description);
    }

    // Validation
    private String validateTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be null or empty");
        }
        return title.trim();
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    // Setters (for frameworks and testing)
    public void setId(Long id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = validateTitle(title);
    }

    public void setDescription(String description) {
        this.description = description != null ? description : "";
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Object methods
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Todo todo = (Todo) o;
        return Objects.equals(id, todo.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Todo{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", completed=" + completed +
                ", createdAt=" + createdAt +
                '}';
    }
}

