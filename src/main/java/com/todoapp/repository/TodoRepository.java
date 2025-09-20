package com.todoapp.repository;

import com.todoapp.domain.Todo;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Todo data access.
 * Follows the Repository pattern for data access abstraction.
 */
public interface TodoRepository {
    
    /**
     * Save a todo item.
     * @param todo the todo to save
     * @return the saved todo with generated ID
     */
    Todo save(Todo todo);
    
    /**
     * Find a todo by its ID.
     * @param id the todo ID
     * @return Optional containing the todo if found
     */
    Optional<Todo> findById(Long id);
    
    /**
     * Find all todos.
     * @return list of all todos
     */
    List<Todo> findAll();
    
    /**
     * Find todos by completion status.
     * @param completed the completion status
     * @return list of todos with the specified completion status
     */
    List<Todo> findByCompleted(boolean completed);
    
    /**
     * Search todos by title or description.
     * @param query the search query
     * @return list of matching todos
     */
    List<Todo> searchByTitleOrDescription(String query);
    
    /**
     * Update a todo.
     * @param todo the todo to update
     * @return the updated todo
     */
    Todo update(Todo todo);
    
    /**
     * Delete a todo by ID.
     * @param id the todo ID
     * @return true if deleted, false if not found
     */
    boolean deleteById(Long id);
    
    /**
     * Delete all completed todos.
     * @return number of deleted todos
     */
    int deleteCompleted();
    
    /**
     * Count all todos.
     * @return total number of todos
     */
    long count();
    
    /**
     * Count todos by completion status.
     * @param completed the completion status
     * @return number of todos with the specified completion status
     */
    long countByCompleted(boolean completed);
    
    /**
     * Check if a todo exists by ID.
     * @param id the todo ID
     * @return true if exists, false otherwise
     */
    boolean existsById(Long id);
}

