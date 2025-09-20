package com.todoapp.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Request DTO for updating a todo.
 */
public class UpdateTodoRequest {
    @JsonProperty("title")
    private String title;

    @JsonProperty("description")
    private String description;

    // Constructors
    public UpdateTodoRequest() {}

    public UpdateTodoRequest(String title, String description) {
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

