package com.todoapp.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.todoapp.domain.Todo;
import com.todoapp.dto.CreateTodoRequest;
import com.todoapp.dto.TodoDto;
import com.todoapp.dto.UpdateTodoRequest;
import com.todoapp.exception.TodoNotFoundException;
import com.todoapp.exception.ValidationException;
import com.todoapp.repository.TodoRepository;
import com.todoapp.service.TodoService;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository todoRepository;

    private TodoService todoService;

    @BeforeEach
    void setUp() {
        todoService = new TodoService(todoRepository);
    }

    @Test
    void createTodo_ValidRequest_ReturnsTodoDto() {
        // Given
        CreateTodoRequest request = new CreateTodoRequest("Test Todo", "Test Description");
        Todo savedTodo = new Todo(1L, "Test Todo", "Test Description", false, 
                LocalDateTime.now(), null, LocalDateTime.now());
        
        when(todoRepository.save(any(Todo.class))).thenReturn(savedTodo);

        // When
        TodoDto result = todoService.createTodo(request);

        // Then
        assertNotNull(result);
        assertEquals("Test Todo", result.getTitle());
        assertEquals("Test Description", result.getDescription());
        assertFalse(result.isCompleted());
        verify(todoRepository).save(any(Todo.class));
    }

    @Test
    void createTodo_NullRequest_ThrowsValidationException() {
        // When & Then
        assertThrows(ValidationException.class, () -> todoService.createTodo(null));
    }

    @Test
    void createTodo_EmptyTitle_ThrowsValidationException() {
        // Given
        CreateTodoRequest request = new CreateTodoRequest("", "Description");

        // When & Then
        assertThrows(ValidationException.class, () -> todoService.createTodo(request));
    }

    @Test
    void getTodoById_ExistingId_ReturnsTodoDto() {
        // Given
        Long id = 1L;
        Todo todo = new Todo(id, "Test Todo", "Test Description", false, 
                LocalDateTime.now(), null, LocalDateTime.now());
        
        when(todoRepository.findById(id)).thenReturn(Optional.of(todo));

        // When
        TodoDto result = todoService.getTodoById(id);

        // Then
        assertNotNull(result);
        assertEquals(id, result.getId());
        assertEquals("Test Todo", result.getTitle());
    }

    @Test
    void getTodoById_NonExistingId_ThrowsTodoNotFoundException() {
        // Given
        Long id = 999L;
        when(todoRepository.findById(id)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(TodoNotFoundException.class, () -> todoService.getTodoById(id));
    }

    @Test
    void getAllTodos_ReturnsAllTodos() {
        // Given
        List<Todo> todos = Arrays.asList(
                new Todo(1L, "Todo 1", "Description 1", false, LocalDateTime.now(), null, LocalDateTime.now()),
                new Todo(2L, "Todo 2", "Description 2", true, LocalDateTime.now(), LocalDateTime.now(), LocalDateTime.now())
        );
        
        when(todoRepository.findAll()).thenReturn(todos);

        // When
        List<TodoDto> result = todoService.getAllTodos();

        // Then
        assertEquals(2, result.size());
        assertEquals("Todo 1", result.get(0).getTitle());
        assertEquals("Todo 2", result.get(1).getTitle());
    }

    @Test
    void toggleTodoCompletion_ExistingTodo_TogglesCompletion() {
        // Given
        Long id = 1L;
        Todo todo = new Todo(id, "Test Todo", "Test Description", false, 
                LocalDateTime.now(), null, LocalDateTime.now());
        
        when(todoRepository.findById(id)).thenReturn(Optional.of(todo));
        when(todoRepository.update(any(Todo.class))).thenReturn(todo);

        // When
        TodoDto result = todoService.toggleTodoCompletion(id);

        // Then
        assertTrue(result.isCompleted());
        verify(todoRepository).update(any(Todo.class));
    }

    @Test
    void deleteTodo_ExistingId_ReturnsTrue() {
        // Given
        Long id = 1L;
        when(todoRepository.deleteById(id)).thenReturn(true);

        // When
        boolean result = todoService.deleteTodo(id);

        // Then
        assertTrue(result);
        verify(todoRepository).deleteById(id);
    }

    @Test
    void getStatistics_ReturnsCorrectStats() {
        // Given
        when(todoRepository.count()).thenReturn(10L);
        when(todoRepository.countByCompleted(true)).thenReturn(6L);
        when(todoRepository.countByCompleted(false)).thenReturn(4L);

        // When
        var stats = todoService.getStatistics();

        // Then
        assertEquals(10, stats.getTotal());
        assertEquals(6, stats.getCompleted());
        assertEquals(4, stats.getPending());
        assertEquals(60.0, stats.getCompletionRate());
    }
}

