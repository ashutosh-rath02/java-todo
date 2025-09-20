package com.todoapp.repository;

import com.todoapp.domain.Todo;
import com.todoapp.exception.DataAccessException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * File-based implementation of TodoRepository.
 * Uses a simple text file for persistence.
 */
public class FileTodoRepository implements TodoRepository {
    
    private static final String DATA_FILE = "todos.txt";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final String FIELD_SEPARATOR = "|";
    private static final String ESCAPE_CHAR = "\\";
    
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final Map<Long, Todo> todoCache = new HashMap<>();
    private boolean cacheLoaded = false;
    
    public FileTodoRepository() {
        loadTodosFromFile();
    }
    
    @Override
    public Todo save(Todo todo) {
        try {
            if (todo.getId() == null) {
                todo.setId(idGenerator.getAndIncrement());
            }
            
            todoCache.put(todo.getId(), todo);
            saveTodosToFile();
            return todo;
        } catch (Exception e) {
            throw new DataAccessException("Failed to save todo", e);
        }
    }
    
    @Override
    public Optional<Todo> findById(Long id) {
        ensureCacheLoaded();
        return Optional.ofNullable(todoCache.get(id));
    }
    
    @Override
    public List<Todo> findAll() {
        ensureCacheLoaded();
        return new ArrayList<>(todoCache.values());
    }
    
    @Override
    public List<Todo> findByCompleted(boolean completed) {
        ensureCacheLoaded();
        return todoCache.values().stream()
                .filter(todo -> todo.isCompleted() == completed)
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Todo> searchByTitleOrDescription(String query) {
        ensureCacheLoaded();
        if (query == null || query.trim().isEmpty()) {
            return findAll();
        }
        
        String lowerQuery = query.toLowerCase();
        return todoCache.values().stream()
                .filter(todo -> todo.getTitle().toLowerCase().contains(lowerQuery) ||
                               todo.getDescription().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }
    
    @Override
    public Todo update(Todo todo) {
        ensureCacheLoaded();
        if (!todoCache.containsKey(todo.getId())) {
            throw new DataAccessException("Todo with id " + todo.getId() + " not found");
        }
        
        todoCache.put(todo.getId(), todo);
        saveTodosToFile();
        return todo;
    }
    
    @Override
    public boolean deleteById(Long id) {
        ensureCacheLoaded();
        boolean removed = todoCache.remove(id) != null;
        if (removed) {
            saveTodosToFile();
        }
        return removed;
    }
    
    @Override
    public int deleteCompleted() {
        ensureCacheLoaded();
        List<Long> completedIds = todoCache.values().stream()
                .filter(Todo::isCompleted)
                .map(Todo::getId)
                .collect(Collectors.toList());
        
        completedIds.forEach(todoCache::remove);
        saveTodosToFile();
        return completedIds.size();
    }
    
    @Override
    public long count() {
        ensureCacheLoaded();
        return todoCache.size();
    }
    
    @Override
    public long countByCompleted(boolean completed) {
        ensureCacheLoaded();
        return todoCache.values().stream()
                .filter(todo -> todo.isCompleted() == completed)
                .count();
    }
    
    @Override
    public boolean existsById(Long id) {
        ensureCacheLoaded();
        return todoCache.containsKey(id);
    }
    
    private void ensureCacheLoaded() {
        if (!cacheLoaded) {
            loadTodosFromFile();
        }
    }
    
    private void loadTodosFromFile() {
        try {
            Path filePath = Paths.get(DATA_FILE);
            if (!Files.exists(filePath)) {
                cacheLoaded = true;
                return;
            }
            
            List<String> lines = Files.readAllLines(filePath);
            todoCache.clear();
            
            long maxId = 0;
            for (String line : lines) {
                if (!line.trim().isEmpty()) {
                    try {
                        Todo todo = parseTodoFromLine(line);
                        todoCache.put(todo.getId(), todo);
                        maxId = Math.max(maxId, todo.getId());
                    } catch (Exception e) {
                        System.err.println("Error parsing todo line: " + e.getMessage());
                    }
                }
            }
            
            idGenerator.set(maxId + 1);
            cacheLoaded = true;
            
        } catch (IOException e) {
            throw new DataAccessException("Failed to load todos from file", e);
        }
    }
    
    private void saveTodosToFile() {
        try {
            Path filePath = Paths.get(DATA_FILE);
            List<String> lines = todoCache.values().stream()
                    .map(this::formatTodoForLine)
                    .collect(Collectors.toList());
            
            Files.write(filePath, lines);
            
        } catch (IOException e) {
            throw new DataAccessException("Failed to save todos to file", e);
        }
    }
    
    private Todo parseTodoFromLine(String line) {
        String[] parts = line.split("\\" + FIELD_SEPARATOR, -1);
        if (parts.length != 7) {
            throw new IllegalArgumentException("Invalid todo line format");
        }
        
        Long id = Long.parseLong(parts[0]);
        String title = unescapeField(parts[1]);
        String description = unescapeField(parts[2]);
        boolean completed = Boolean.parseBoolean(parts[3]);
        LocalDateTime createdAt = LocalDateTime.parse(parts[4], DATE_TIME_FORMATTER);
        LocalDateTime completedAt = parts[5].equals("null") ? null : LocalDateTime.parse(parts[5], DATE_TIME_FORMATTER);
        LocalDateTime updatedAt = LocalDateTime.parse(parts[6], DATE_TIME_FORMATTER);
        
        return new Todo(id, title, description, completed, createdAt, completedAt, updatedAt);
    }
    
    private String formatTodoForLine(Todo todo) {
        return String.join(FIELD_SEPARATOR,
                todo.getId().toString(),
                escapeField(todo.getTitle()),
                escapeField(todo.getDescription()),
                String.valueOf(todo.isCompleted()),
                todo.getCreatedAt().format(DATE_TIME_FORMATTER),
                todo.getCompletedAt() != null ? todo.getCompletedAt().format(DATE_TIME_FORMATTER) : "null",
                todo.getUpdatedAt().format(DATE_TIME_FORMATTER)
        );
    }
    
    private String escapeField(String field) {
        if (field == null) return "";
        return field.replace(ESCAPE_CHAR, ESCAPE_CHAR + ESCAPE_CHAR)
                   .replace(FIELD_SEPARATOR, ESCAPE_CHAR + FIELD_SEPARATOR);
    }
    
    private String unescapeField(String field) {
        if (field == null) return "";
        return field.replace(ESCAPE_CHAR + FIELD_SEPARATOR, FIELD_SEPARATOR)
                   .replace(ESCAPE_CHAR + ESCAPE_CHAR, ESCAPE_CHAR);
    }
}

