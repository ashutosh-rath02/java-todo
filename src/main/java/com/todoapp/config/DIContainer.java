package com.todoapp.config;

import com.todoapp.controller.TodoController;
import com.todoapp.repository.FileTodoRepository;
import com.todoapp.repository.TodoRepository;
import com.todoapp.service.TodoService;

/**
 * Simple dependency injection container.
 * Manages object creation and dependency wiring.
 */
public class DIContainer {
    
    private static DIContainer instance;
    private TodoRepository todoRepository;
    private TodoService todoService;
    private TodoController todoController;
    
    private DIContainer() {
        initializeBeans();
    }
    
    public static DIContainer getInstance() {
        if (instance == null) {
            synchronized (DIContainer.class) {
                if (instance == null) {
                    instance = new DIContainer();
                }
            }
        }
        return instance;
    }
    
    private void initializeBeans() {
        // Initialize repository
        todoRepository = new FileTodoRepository();
        
        // Initialize service with repository dependency
        todoService = new TodoService(todoRepository);
        
        // Initialize controller with service dependency
        todoController = new TodoController(todoService);
    }
    
    public TodoRepository getTodoRepository() {
        return todoRepository;
    }
    
    public TodoService getTodoService() {
        return todoService;
    }
    
    public TodoController getTodoController() {
        return todoController;
    }
    
    // Method to reset the container (useful for testing)
    public void reset() {
        synchronized (DIContainer.class) {
            instance = null;
        }
    }
}

