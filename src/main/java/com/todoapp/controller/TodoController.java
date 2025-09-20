package com.todoapp.controller;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import com.todoapp.dto.*;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.exception.ValidationException;
import com.todoapp.service.TodoService;

/**
 * REST Controller for Todo operations.
 * Handles HTTP requests and responses.
 */
public class TodoController {
    
    private final TodoService todoService;
    
    public TodoController(TodoService todoService) {
        this.todoService = todoService;
    }
    
    /**
     * Handle GET /api/todos
     */
    public ApiResponse<List<TodoDto>> getAllTodos(String query) {
        try {
            List<TodoDto> todos;
            if (query != null && !query.trim().isEmpty()) {
                todos = todoService.searchTodos(query);
            } else {
                todos = todoService.getAllTodos();
            }
            return ApiResponse.success(todos);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve todos", e.getMessage());
        }
    }
    
    /**
     * Handle GET /api/todos?filter=completed|pending
     */
    public ApiResponse<List<TodoDto>> getTodosByFilter(String filter) {
        try {
            List<TodoDto> todos;
            if ("completed".equals(filter)) {
                todos = todoService.getTodosByCompleted(true);
            } else if ("pending".equals(filter)) {
                todos = todoService.getTodosByCompleted(false);
            } else {
                todos = todoService.getAllTodos();
            }
            return ApiResponse.success(todos);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve todos", e.getMessage());
        }
    }
    
    /**
     * Handle GET /api/todos/{id}
     */
    public ApiResponse<TodoDto> getTodoById(Long id) {
        try {
            TodoDto todo = todoService.getTodoById(id);
            return ApiResponse.success(todo);
        } catch (TodoNotFoundException e) {
            return ApiResponse.error("Todo not found", e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve todo", e.getMessage());
        }
    }
    
    /**
     * Handle POST /api/todos/add
     */
    public ApiResponse<TodoDto> createTodo(String requestBody) {
        try {
            CreateTodoRequest request = parseCreateRequest(requestBody);
            TodoDto todo = todoService.createTodo(request);
            return ApiResponse.success("Todo created successfully", todo);
        } catch (ValidationException e) {
            return ApiResponse.error("Validation failed", e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Failed to create todo", e.getMessage());
        }
    }
    
    /**
     * Handle POST /api/todos/toggle
     */
    public ApiResponse<TodoDto> toggleTodo(String requestBody) {
        try {
            Long id = parseIdFromRequestBody(requestBody);
            TodoDto todo = todoService.toggleTodoCompletion(id);
            return ApiResponse.success("Todo toggled successfully", todo);
        } catch (TodoNotFoundException e) {
            return ApiResponse.error("Todo not found", e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Failed to toggle todo", e.getMessage());
        }
    }
    
    /**
     * Handle POST /api/todos/edit
     */
    public ApiResponse<TodoDto> updateTodo(String requestBody) {
        try {
            UpdateTodoRequest request = parseUpdateRequest(requestBody);
            Long id = parseIdFromRequestBody(requestBody);
            TodoDto todo = todoService.updateTodo(id, request);
            return ApiResponse.success("Todo updated successfully", todo);
        } catch (TodoNotFoundException e) {
            return ApiResponse.error("Todo not found", e.getMessage());
        } catch (ValidationException e) {
            return ApiResponse.error("Validation failed", e.getMessage());
        } catch (Exception e) {
            return ApiResponse.error("Failed to update todo", e.getMessage());
        }
    }
    
    /**
     * Handle POST /api/todos/delete
     */
    public ApiResponse<Void> deleteTodo(String requestBody) {
        try {
            Long id = parseIdFromRequestBody(requestBody);
            boolean deleted = todoService.deleteTodo(id);
            if (deleted) {
                return ApiResponse.success("Todo deleted successfully");
            } else {
                return ApiResponse.error("Todo not found");
            }
        } catch (Exception e) {
            return ApiResponse.error("Failed to delete todo", e.getMessage());
        }
    }
    
    /**
     * Handle GET /api/stats
     */
    public ApiResponse<TodoStatsDto> getStatistics() {
        try {
            TodoStatsDto stats = todoService.getStatistics();
            return ApiResponse.success(stats);
        } catch (Exception e) {
            return ApiResponse.error("Failed to retrieve statistics", e.getMessage());
        }
    }
    
    /**
     * Handle POST /api/todos/clear-completed
     */
    public ApiResponse<Integer> clearCompletedTodos() {
        try {
            int deletedCount = todoService.deleteCompletedTodos();
            return ApiResponse.success("Cleared " + deletedCount + " completed todos", deletedCount);
        } catch (Exception e) {
            return ApiResponse.error("Failed to clear completed todos", e.getMessage());
        }
    }
    
    // Helper methods for parsing request bodies
    private CreateTodoRequest parseCreateRequest(String requestBody) {
        Map<String, String> params = parseFormData(requestBody);
        return new CreateTodoRequest(params.get("title"), params.get("description"));
    }
    
    private UpdateTodoRequest parseUpdateRequest(String requestBody) {
        Map<String, String> params = parseFormData(requestBody);
        return new UpdateTodoRequest(params.get("title"), params.get("description"));
    }
    
    private Long parseIdFromRequestBody(String requestBody) {
        Map<String, String> params = parseFormData(requestBody);
        String idStr = params.get("id");
        if (idStr == null || idStr.trim().isEmpty()) {
            throw new ValidationException("ID is required");
        }
        try {
            return Long.parseLong(idStr);
        } catch (NumberFormatException e) {
            throw new ValidationException("Invalid ID format");
        }
    }
    
    private Map<String, String> parseFormData(String formData) {
        Map<String, String> params = new java.util.HashMap<>();
        if (formData == null || formData.trim().isEmpty()) {
            return params;
        }
        
        String[] pairs = formData.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                try {
                    String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8);
                    params.put(key, value);
                } catch (Exception e) {
                    // Skip invalid pairs
                }
            }
        }
        return params;
    }
}

