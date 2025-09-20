package com.todoapp.exception;

/**
 * Exception thrown when a todo is not found.
 */
public class TodoNotFoundException extends TodoException {
    public TodoNotFoundException(Long id) {
        super("Todo with id " + id + " not found");
    }

    public TodoNotFoundException(String message) {
        super(message);
    }
}

