package com.example.todoapp.service;

import com.example.todoapp.entitiy.Todo;
import com.example.todoapp.exception.TaskNotFoundException;
import com.example.todoapp.repository.TodoRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository repository;

    public TodoService(TodoRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Todo> getAllTasks() {
        return repository.findAll();
    }

    @Transactional
    public Todo addTask(Todo task) {
        validateTitle(task.getTitle());
        return repository.save(task);
    }

    @Transactional(readOnly = true)
    public Optional<Todo> getTaskById(Long id) {
        return repository.findById(id);
    }

    @Transactional
    public Todo updateTaskById(Long id, Todo updatedTask) {

        validateTitle(updatedTask.getTitle());
        Optional<Todo> existedTask = getTaskById(id);

        if (existedTask.isEmpty()) {
            throw new TaskNotFoundException("Task not found");
        }

        Todo task = existedTask.get();

        task.setTitle(updatedTask.getTitle());
        task.setDescription(updatedTask.getDescription());
        task.setCompleted(updatedTask.getCompleted());

        return repository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        if (!repository.existsById(id)) {
            throw new TaskNotFoundException("Task not found with id: " + id);
        }

        repository.deleteById(id);
    }

    @Transactional
    public void changeStatus(Long id) {
        Optional<Todo> existedTask = getTaskById(id);

        if (existedTask.isEmpty()) {
            throw new TaskNotFoundException("Task not found");
        }

        Todo task = existedTask.get();
        task.setCompleted(!task.getCompleted());
        repository.save(task);
    }

    private void validateTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be empty");
        }
    }
}
