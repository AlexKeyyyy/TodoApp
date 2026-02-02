package com.example.todoapp.controller;

import com.example.todoapp.entitiy.Todo;
import com.example.todoapp.service.TodoService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/todo")
@AllArgsConstructor
public class TodoController {

    private final TodoService service;

    @GetMapping
    public List<Todo> getAllTasks() {
        return service.getAllTasks();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo addTask(@RequestBody Todo task) {
        return service.addTask(task);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Todo> getTaskById(@PathVariable Long id) {
        return service.getTaskById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Todo> updateTask(@PathVariable Long id, @RequestBody Todo task) {
        Todo updated = service.updateTaskById(id, task);
        return ResponseEntity.ok(updated);
    }

    public ResponseEntity<Void> changeStatus(@PathVariable Long id) {
        service.changeStatus(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTask(@PathVariable Long id) {
        service.deleteTask(id);
    }
}
