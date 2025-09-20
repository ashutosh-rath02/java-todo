package com.todoapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request DTO for creating a new todo.
 */
public class CreateTodoRequest {
    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    // Constructors
    public CreateTodoRequest() {}

    public CreateTodoRequest(String title, String description) {
        this.title = title;
        this.description = description;
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}

