package com.todoapp.service;

import com.todoapp.domain.Todo;
import com.todoapp.dto.CreateTodoRequest;
import com.todoapp.dto.TodoDto;
import com.todoapp.dto.TodoStatsDto;
import com.todoapp.dto.UpdateTodoRequest;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.exception.ValidationException;
import com.todoapp.repository.TodoRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for Todo business logic.
 * Contains all business rules and orchestrates data access.
 */
public class TodoService {
    
    private final TodoRepository todoRepository;
    
    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }
    
    /**
     * Create a new todo.
     * @param request the create request
     * @return the created todo DTO
     */
    public TodoDto createTodo(CreateTodoRequest request) {
        validateCreateRequest(request);
        
        Todo todo = new Todo(request.getTitle(), request.getDescription());
        Todo savedTodo = todoRepository.save(todo);
        
        return convertToDto(savedTodo);
    }
    
    /**
     * Get a todo by ID.
     * @param id the todo ID
     * @return the todo DTO
     * @throws TodoNotFoundException if todo not found
     */
    public TodoDto getTodoById(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        return convertToDto(todo);
    }
    
    /**
     * Get all todos.
     * @return list of all todo DTOs
     */
    public List<TodoDto> getAllTodos() {
        return todoRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Get todos by completion status.
     * @param completed the completion status
     * @return list of todo DTOs
     */
    public List<TodoDto> getTodosByCompleted(boolean completed) {
        return todoRepository.findByCompleted(completed).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Search todos by query.
     * @param query the search query
     * @return list of matching todo DTOs
     */
    public List<TodoDto> searchTodos(String query) {
        return todoRepository.searchByTitleOrDescription(query).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    /**
     * Update a todo.
     * @param id the todo ID
     * @param request the update request
     * @return the updated todo DTO
     * @throws TodoNotFoundException if todo not found
     */
    public TodoDto updateTodo(Long id, UpdateTodoRequest request) {
        validateUpdateRequest(request);
        
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        todo.updateContent(request.getTitle(), request.getDescription());
        Todo updatedTodo = todoRepository.update(todo);
        
        return convertToDto(updatedTodo);
    }
    
    /**
     * Toggle todo completion status.
     * @param id the todo ID
     * @return the updated todo DTO
     * @throws TodoNotFoundException if todo not found
     */
    public TodoDto toggleTodoCompletion(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        todo.toggleCompletion();
        Todo updatedTodo = todoRepository.update(todo);
        
        return convertToDto(updatedTodo);
    }
    
    /**
     * Mark todo as completed.
     * @param id the todo ID
     * @return the updated todo DTO
     * @throws TodoNotFoundException if todo not found
     */
    public TodoDto completeTodo(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        todo.markAsCompleted();
        Todo updatedTodo = todoRepository.update(todo);
        
        return convertToDto(updatedTodo);
    }
    
    /**
     * Mark todo as pending.
     * @param id the todo ID
     * @return the updated todo DTO
     * @throws TodoNotFoundException if todo not found
     */
    public TodoDto uncompleteTodo(Long id) {
        Todo todo = todoRepository.findById(id)
                .orElseThrow(() -> new TodoNotFoundException(id));
        
        todo.markAsPending();
        Todo updatedTodo = todoRepository.update(todo);
        
        return convertToDto(updatedTodo);
    }
    
    /**
     * Delete a todo.
     * @param id the todo ID
     * @return true if deleted, false if not found
     */
    public boolean deleteTodo(Long id) {
        return todoRepository.deleteById(id);
    }
    
    /**
     * Delete all completed todos.
     * @return number of deleted todos
     */
    public int deleteCompletedTodos() {
        return todoRepository.deleteCompleted();
    }
    
    /**
     * Get todo statistics.
     * @return statistics DTO
     */
    public TodoStatsDto getStatistics() {
        long total = todoRepository.count();
        long completed = todoRepository.countByCompleted(true);
        long pending = todoRepository.countByCompleted(false);
        
        return new TodoStatsDto(total, completed, pending);
    }
    
    /**
     * Check if a todo exists.
     * @param id the todo ID
     * @return true if exists, false otherwise
     */
    public boolean todoExists(Long id) {
        return todoRepository.existsById(id);
    }
    
    // Validation methods
    private void validateCreateRequest(CreateTodoRequest request) {
        if (request == null) {
            throw new ValidationException("Create request cannot be null");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ValidationException("Title is required");
        }
    }
    
    private void validateUpdateRequest(UpdateTodoRequest request) {
        if (request == null) {
            throw new ValidationException("Update request cannot be null");
        }
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new ValidationException("Title is required");
        }
    }
    
    // Conversion methods
    private TodoDto convertToDto(Todo todo) {
        TodoDto dto = new TodoDto();
        dto.setId(todo.getId());
        dto.setTitle(todo.getTitle());
        dto.setDescription(todo.getDescription());
        dto.setCompleted(todo.isCompleted());
        dto.setCreatedAt(todo.getCreatedAt());
        dto.setCompletedAt(todo.getCompletedAt());
        dto.setUpdatedAt(todo.getUpdatedAt());
        return dto;
    }
}

