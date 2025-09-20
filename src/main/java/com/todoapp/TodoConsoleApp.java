package com.todoapp;

import com.todoapp.config.DIContainer;
import com.todoapp.dto.CreateTodoRequest;
import com.todoapp.dto.TodoDto;
import com.todoapp.dto.TodoStatsDto;
import com.todoapp.dto.UpdateTodoRequest;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.exception.ValidationException;
import com.todoapp.service.TodoService;

import java.util.List;
import java.util.Scanner;

/**
 * Console-based Todo Application using the new architecture.
 * Demonstrates clean separation of concerns and dependency injection.
 */
public class TodoConsoleApp {
    
    private final TodoService todoService;
    private final Scanner scanner;
    
    public TodoConsoleApp() {
        DIContainer container = DIContainer.getInstance();
        this.todoService = container.getTodoService();
        this.scanner = new Scanner(System.in);
    }
    
    public static void main(String[] args) {
        TodoConsoleApp app = new TodoConsoleApp();
        app.run();
    }
    
    public void run() {
        System.out.println("=== Welcome to Java Todo App (Enterprise Edition) ===");
        System.out.println("Type 'help' for available commands");
        
        while (true) {
            System.out.print("\n> ");
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                continue;
            }
            
            String[] parts = input.split(" ", 2);
            String command = parts[0].toLowerCase();
            String args = parts.length > 1 ? parts[1] : "";
            
            try {
                switch (command) {
                    case "add":
                        addTodo(args);
                        break;
                    case "list":
                        listTodos(args);
                        break;
                    case "complete":
                        completeTodo(args);
                        break;
                    case "toggle":
                        toggleTodo(args);
                        break;
                    case "edit":
                        editTodo(args);
                        break;
                    case "delete":
                        deleteTodo(args);
                        break;
                    case "search":
                        searchTodos(args);
                        break;
                    case "clear":
                        clearTodos(args);
                        break;
                    case "stats":
                        showStats();
                        break;
                    case "help":
                        showHelp();
                        break;
                    case "quit":
                    case "exit":
                        System.out.println("Goodbye!");
                        return;
                    default:
                        System.out.println("Unknown command. Type 'help' for available commands.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private void addTodo(String args) {
        if (args.isEmpty()) {
            System.out.print("Enter todo title: ");
            String title = scanner.nextLine().trim();
            if (title.isEmpty()) {
                System.out.println("Title cannot be empty!");
                return;
            }
            System.out.print("Enter description (optional): ");
            String description = scanner.nextLine().trim();
            
            CreateTodoRequest request = new CreateTodoRequest(title, description);
            TodoDto todo = todoService.createTodo(request);
            System.out.println("Todo added successfully! ID: " + todo.getId());
        } else {
            String[] parts = args.split(":", 2);
            String title = parts[0].trim();
            String description = parts.length > 1 ? parts[1].trim() : "";
            
            CreateTodoRequest request = new CreateTodoRequest(title, description);
            TodoDto todo = todoService.createTodo(request);
            System.out.println("Todo added successfully! ID: " + todo.getId());
        }
    }
    
    private void listTodos(String args) {
        List<TodoDto> todos;
        
        if (args.isEmpty()) {
            todos = todoService.getAllTodos();
        } else {
            switch (args.toLowerCase()) {
                case "completed":
                    todos = todoService.getTodosByCompleted(true);
                    break;
                case "pending":
                    todos = todoService.getTodosByCompleted(false);
                    break;
                default:
                    todos = todoService.getAllTodos();
            }
        }
        
        if (todos.isEmpty()) {
            System.out.println("No todos found.");
            return;
        }
        
        System.out.println("\n=== Todo List ===");
        for (TodoDto todo : todos) {
            String status = todo.isCompleted() ? "✓" : "○";
            System.out.printf("[%s] %d. %s - %s%n", 
                status, todo.getId(), todo.getTitle(), todo.getDescription());
        }
    }
    
    private void completeTodo(String args) {
        Long id = parseId(args);
        if (id == null) return;
        
        try {
            TodoDto todo = todoService.completeTodo(id);
            System.out.println("Todo marked as completed!");
        } catch (TodoNotFoundException e) {
            System.out.println("Todo not found with ID: " + id);
        }
    }
    
    private void toggleTodo(String args) {
        Long id = parseId(args);
        if (id == null) return;
        
        try {
            TodoDto todo = todoService.toggleTodoCompletion(id);
            System.out.println("Todo " + (todo.isCompleted() ? "completed" : "uncompleted") + "!");
        } catch (TodoNotFoundException e) {
            System.out.println("Todo not found with ID: " + id);
        }
    }
    
    private void editTodo(String args) {
        Long id = parseId(args);
        if (id == null) return;
        
        try {
            TodoDto currentTodo = todoService.getTodoById(id);
            System.out.println("Current todo: " + currentTodo.getTitle() + " - " + currentTodo.getDescription());
            
            System.out.print("Enter new title (press Enter to keep current): ");
            String newTitle = scanner.nextLine().trim();
            if (newTitle.isEmpty()) {
                newTitle = currentTodo.getTitle();
            }
            
            System.out.print("Enter new description (press Enter to keep current): ");
            String newDescription = scanner.nextLine().trim();
            if (newDescription.isEmpty()) {
                newDescription = currentTodo.getDescription();
            }
            
            UpdateTodoRequest request = new UpdateTodoRequest(newTitle, newDescription);
            TodoDto updatedTodo = todoService.updateTodo(id, request);
            System.out.println("Todo updated successfully!");
            
        } catch (TodoNotFoundException e) {
            System.out.println("Todo not found with ID: " + id);
        } catch (ValidationException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }
    
    private void deleteTodo(String args) {
        Long id = parseId(args);
        if (id == null) return;
        
        try {
            TodoDto todo = todoService.getTodoById(id);
            System.out.print("Are you sure you want to delete '" + todo.getTitle() + "'? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            
            if (confirm.equals("y") || confirm.equals("yes")) {
                boolean deleted = todoService.deleteTodo(id);
                if (deleted) {
                    System.out.println("Todo deleted successfully!");
                } else {
                    System.out.println("Todo not found.");
                }
            } else {
                System.out.println("Deletion cancelled.");
            }
        } catch (TodoNotFoundException e) {
            System.out.println("Todo not found with ID: " + id);
        }
    }
    
    private void searchTodos(String args) {
        if (args.isEmpty()) {
            System.out.print("Enter search query: ");
            args = scanner.nextLine().trim();
        }
        
        List<TodoDto> results = todoService.searchTodos(args);
        
        if (results.isEmpty()) {
            System.out.println("No todos found matching '" + args + "'");
            return;
        }
        
        System.out.println("\n=== Search Results ===");
        for (TodoDto todo : results) {
            String status = todo.isCompleted() ? "✓" : "○";
            System.out.printf("[%s] %d. %s - %s%n", 
                status, todo.getId(), todo.getTitle(), todo.getDescription());
        }
    }
    
    private void clearTodos(String args) {
        if (args.toLowerCase().equals("completed")) {
            try {
                int count = todoService.deleteCompletedTodos();
                System.out.println("Cleared " + count + " completed todos!");
            } catch (Exception e) {
                System.out.println("Error clearing completed todos: " + e.getMessage());
            }
        } else {
            System.out.print("Are you sure you want to clear ALL todos? (y/N): ");
            String confirm = scanner.nextLine().trim().toLowerCase();
            if (confirm.equals("y") || confirm.equals("yes")) {
                // This would require a new method in the service
                System.out.println("Clear all functionality not implemented in this version.");
            } else {
                System.out.println("Clear operation cancelled.");
            }
        }
    }
    
    private void showStats() {
        try {
            TodoStatsDto stats = todoService.getStatistics();
            System.out.println("\n=== Statistics ===");
            System.out.println("Total todos: " + stats.getTotal());
            System.out.println("Completed: " + stats.getCompleted());
            System.out.println("Pending: " + stats.getPending());
            System.out.printf("Completion rate: %.1f%%%n", stats.getCompletionRate());
        } catch (Exception e) {
            System.out.println("Error retrieving statistics: " + e.getMessage());
        }
    }
    
    private void showHelp() {
        System.out.println("\n=== Available Commands ===");
        System.out.println("add [title:description]  - Add a new todo");
        System.out.println("list [completed|pending] - List all todos (or filter)");
        System.out.println("complete <id>           - Mark todo as completed");
        System.out.println("toggle <id>             - Toggle completion status");
        System.out.println("edit <id>               - Edit a todo");
        System.out.println("delete <id>             - Delete a todo");
        System.out.println("search <query>          - Search todos");
        System.out.println("clear [completed]      - Clear completed todos");
        System.out.println("stats                   - Show statistics");
        System.out.println("help                    - Show this help");
        System.out.println("quit/exit               - Exit the application");
        System.out.println("\nExamples:");
        System.out.println("  add Buy groceries:Get milk and bread");
        System.out.println("  list completed");
        System.out.println("  complete 1");
        System.out.println("  search grocery");
    }
    
    private Long parseId(String args) {
        if (args.isEmpty()) {
            System.out.print("Enter todo ID: ");
            args = scanner.nextLine().trim();
        }
        
        try {
            return Long.parseLong(args);
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid ID number.");
            return null;
        }
    }
}

