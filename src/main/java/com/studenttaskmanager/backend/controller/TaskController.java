
package com.studenttaskmanager.backend.controller;

import com.studenttaskmanager.backend.model.Task;
import com.studenttaskmanager.backend.model.User;
import com.studenttaskmanager.backend.repository.TaskRepository;
import com.studenttaskmanager.backend.repository.UserRepository;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:5173")
public class TaskController {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public TaskController(
            TaskRepository taskRepository,
            UserRepository userRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }

    @GetMapping
    public List<Task> getAllTasks() {
        User user = getLoggedInUser();
        return taskRepository.findByUserId(user.getId());
    }

    @PostMapping
    public Task createTask(@RequestBody Task task) {
        User user = getLoggedInUser();
        task.setUser(user);
        return taskRepository.save(task);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(
            @PathVariable Long id,
            @RequestBody Task updatedTask) {

        User user = getLoggedInUser();

        Task existingTask = taskRepository.findById(id)
                .orElse(null);

        if (existingTask == null) {
            return ResponseEntity.notFound().build();
        }

        if (existingTask.getUser() == null ||
                !existingTask.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        existingTask.setTitle(updatedTask.getTitle());
        existingTask.setDescription(updatedTask.getDescription());
        existingTask.setPriority(updatedTask.getPriority());
        existingTask.setDueDate(updatedTask.getDueDate());
        existingTask.setCompleted(updatedTask.isCompleted());
        existingTask.setProjectId(updatedTask.getProjectId());

        return ResponseEntity.ok(taskRepository.save(existingTask));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {

        User user = getLoggedInUser();

        Task existingTask = taskRepository.findById(id)
                .orElse(null);

        if (existingTask == null) {
            return ResponseEntity.notFound().build();
        }

        if (existingTask.getUser() == null ||
                !existingTask.getUser().getId().equals(user.getId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        taskRepository.delete(existingTask);

        return ResponseEntity.noContent().build();
    }
}
