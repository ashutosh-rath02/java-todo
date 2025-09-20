package com.todoapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.todoapp.config.AppConfig;
import com.todoapp.config.DIContainer;
import com.todoapp.controller.TodoController;
import com.todoapp.dto.ApiResponse;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.Executors;
import java.util.function.Function;

/**
 * Modern HTTP server for the Todo Web Interface.
 * Uses proper separation of concerns and dependency injection.
 */
public class TodoWebServer {
    
    private HttpServer server;
    private final TodoController todoController;
    private final ObjectMapper objectMapper;
    
    public TodoWebServer() {
        DIContainer container = DIContainer.getInstance();
        this.todoController = container.getTodoController();
        this.objectMapper = new ObjectMapper();
    }
    
    public void start() throws IOException {
        int port = AppConfig.getServerPort();
        String host = AppConfig.getServerHost();
        
        server = HttpServer.create(new InetSocketAddress(host, port), 0);
        
        // Serve static files (HTML, CSS, JS)
        server.createContext("/", new StaticFileHandler());
        
        // API endpoints using generic handler
        server.createContext("/api/todos", new GenericApiHandler("GET", exchange -> {
            String query = exchange.getRequestURI().getQuery();
            String filter = null;
            
            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    if (param.startsWith("filter=")) {
                        filter = param.substring(7);
                    }
                }
            }
            
            return filter != null ? todoController.getTodosByFilter(filter) : todoController.getAllTodos(null);
        }));
        
        server.createContext("/api/todos/add", new GenericApiHandler("POST", 
            exchange -> {
                try {
                    return todoController.createTodo(readRequestBody(exchange));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        
        server.createContext("/api/todos/toggle", new GenericApiHandler("POST", 
            exchange -> {
                try {
                    return todoController.toggleTodo(readRequestBody(exchange));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        
        server.createContext("/api/todos/edit", new GenericApiHandler("POST", 
            exchange -> {
                try {
                    return todoController.updateTodo(readRequestBody(exchange));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        
        server.createContext("/api/todos/delete", new GenericApiHandler("POST", 
            exchange -> {
                try {
                    return todoController.deleteTodo(readRequestBody(exchange));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }));
        
        server.createContext("/api/todos/clear-completed", new GenericApiHandler("POST", 
            exchange -> todoController.clearCompletedTodos()));
        
        server.createContext("/api/stats", new GenericApiHandler("GET", 
            exchange -> todoController.getStatistics()));
        
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        
        System.out.println("Todo Web Server started on http://" + host + ":" + port);
        System.out.println("Open your browser and navigate to: http://" + host + ":" + port);
        System.out.println("Configuration loaded from: " + AppConfig.getAllProperties().size() + " properties");
    }
    
    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Server stopped");
        }
    }
    
    /**
     * Generic API handler that eliminates repetitive code
     */
    class GenericApiHandler implements HttpHandler {
        private final String expectedMethod;
        private final Function<HttpExchange, ApiResponse<?>> handler;
        
        public GenericApiHandler(String expectedMethod, Function<HttpExchange, ApiResponse<?>> handler) {
            this.expectedMethod = expectedMethod;
            this.handler = handler;
        }
        
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!exchange.getRequestMethod().equals(expectedMethod)) {
                sendErrorResponse(exchange, 405, "Method Not Allowed");
                return;
            }
            
            try {
                ApiResponse<?> response = handler.apply(exchange);
                int statusCode = determineStatusCode(response, expectedMethod);
                sendJsonResponse(exchange, statusCode, response);
                
            } catch (Exception e) {
                sendErrorResponse(exchange, 500, "Internal Server Error: " + e.getMessage());
            }
        }
        
        private int determineStatusCode(ApiResponse<?> response, String method) {
            if (!response.isSuccess()) {
                return method.equals("POST") ? 400 : 404;
            }
            return method.equals("POST") && response.getMessage().contains("created") ? 201 : 200;
        }
    }
    
    /**
     * Handler for serving static files (HTML, CSS, JS)
     */
    class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Default to index.html for root path
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            try {
                // Read the file
                byte[] content = Files.readAllBytes(Paths.get("." + path));
                
                // Set content type
                String contentType = getContentType(path);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                setCorsHeaders(exchange);
                
                exchange.sendResponseHeaders(200, content.length);
                OutputStream os = exchange.getResponseBody();
                os.write(content);
                os.close();
                
            } catch (IOException e) {
                // File not found, return 404
                String response = "404 Not Found";
                exchange.getResponseHeaders().set("Content-Type", "text/plain");
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".json")) return "application/json";
            return "text/plain";
        }
    }
    
    // Helper methods
    private String readRequestBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            sb.append(line);
        }
        return sb.toString();
    }
    
    private void sendJsonResponse(HttpExchange exchange, int statusCode, Object response) throws IOException {
        String json = objectMapper.writeValueAsString(response);
        
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        setCorsHeaders(exchange);
        exchange.sendResponseHeaders(statusCode, json.length());
        
        OutputStream os = exchange.getResponseBody();
        os.write(json.getBytes());
        os.close();
    }
    
    private void sendErrorResponse(HttpExchange exchange, int statusCode, String message) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/plain");
        setCorsHeaders(exchange);
        exchange.sendResponseHeaders(statusCode, message.length());
        
        OutputStream os = exchange.getResponseBody();
        os.write(message.getBytes());
        os.close();
    }
    
    private void setCorsHeaders(HttpExchange exchange) {
        if (AppConfig.isCorsEnabled()) {
            exchange.getResponseHeaders().set("Access-Control-Allow-Origin", AppConfig.getAllowedOrigins());
            exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization");
        }
    }
    
    public static void main(String[] args) {
        int port = AppConfig.getServerPort();
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Invalid port number, using configured port: " + port);
            }
        }
        
        try {
            TodoWebServer server = new TodoWebServer();
            server.start();
            
            // Keep the server running
            System.out.println("Press Enter to stop the server...");
            System.in.read();
            server.stop();
            
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
        }
    }
}

