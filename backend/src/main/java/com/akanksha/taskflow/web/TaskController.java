package com.akanksha.taskflow.web;

import com.akanksha.taskflow.domain.Task;
import com.akanksha.taskflow.repo.TaskRepository;
import com.akanksha.taskflow.security.CurrentUser;
import com.akanksha.taskflow.web.dto.TaskResponse;
import com.akanksha.taskflow.web.dto.TaskUpdateRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public TaskController(TaskRepository tasks, CurrentUser currentUser) {
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    @GetMapping("/{taskId}")
    public TaskResponse get(@PathVariable Long taskId) {
        return TaskResponse.from(requireOwned(taskId));
    }

    @PatchMapping("/{taskId}")
    public TaskResponse update(@PathVariable Long taskId, @Valid @RequestBody TaskUpdateRequest request) {
        Task task = requireOwned(taskId);
        if (request.title() != null) {
            task.setTitle(request.title().trim());
        }
        if (request.description() != null) {
            task.setDescription(request.description());
        }
        if (request.status() != null) {
            task.setStatus(request.status());
        }
        if (request.priority() != null) {
            task.setPriority(request.priority());
        }
        if (request.dueDate() != null) {
            task.setDueDate(request.dueDate());
        }
        return TaskResponse.from(tasks.save(task));
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> delete(@PathVariable Long taskId) {
        tasks.delete(requireOwned(taskId));
        return ResponseEntity.noContent().build();
    }

    private Task requireOwned(Long taskId) {
        Long ownerId = currentUser.require().getId();
        return tasks.findByIdAndProjectOwnerId(taskId, ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Task not found"));
    }
}
