package com.akanksha.taskflow.web;

import com.akanksha.taskflow.domain.Project;
import com.akanksha.taskflow.domain.Task;
import com.akanksha.taskflow.domain.TaskPriority;
import com.akanksha.taskflow.domain.TaskStatus;
import com.akanksha.taskflow.repo.ProjectRepository;
import com.akanksha.taskflow.repo.TaskRepository;
import com.akanksha.taskflow.security.CurrentUser;
import com.akanksha.taskflow.web.dto.ProjectRequest;
import com.akanksha.taskflow.web.dto.ProjectResponse;
import com.akanksha.taskflow.web.dto.TaskRequest;
import com.akanksha.taskflow.web.dto.TaskResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final CurrentUser currentUser;

    public ProjectController(
            ProjectRepository projects, TaskRepository tasks, CurrentUser currentUser) {
        this.projects = projects;
        this.tasks = tasks;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<ProjectResponse> list() {
        Long ownerId = currentUser.require().getId();
        return projects.findByOwnerIdOrderByCreatedAtDesc(ownerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(@Valid @RequestBody ProjectRequest request) {
        Project project = projects.save(new Project(
                request.name().trim(), request.description(), currentUser.require()));
        return ResponseEntity.created(URI.create("/api/projects/" + project.getId()))
                .body(toResponse(project));
    }

    @GetMapping("/{projectId}")
    public ProjectResponse get(@PathVariable Long projectId) {
        return toResponse(requireOwned(projectId));
    }

    @PutMapping("/{projectId}")
    public ProjectResponse update(@PathVariable Long projectId, @Valid @RequestBody ProjectRequest request) {
        Project project = requireOwned(projectId);
        project.setName(request.name().trim());
        project.setDescription(request.description());
        return toResponse(projects.save(project));
    }

    @DeleteMapping("/{projectId}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable Long projectId) {
        Project project = requireOwned(projectId);
        tasks.deleteByProjectId(project.getId());
        projects.delete(project);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{projectId}/tasks")
    public List<TaskResponse> listTasks(
            @PathVariable Long projectId,
            @RequestParam(required = false) TaskStatus status) {
        requireOwned(projectId);
        List<Task> found = status == null
                ? tasks.findByProjectIdOrderByCreatedAtDesc(projectId)
                : tasks.findByProjectIdAndStatusOrderByCreatedAtDesc(projectId, status);
        return found.stream().map(TaskResponse::from).toList();
    }

    @PostMapping("/{projectId}/tasks")
    public ResponseEntity<TaskResponse> addTask(
            @PathVariable Long projectId, @Valid @RequestBody TaskRequest request) {
        Project project = requireOwned(projectId);
        Task task = new Task(request.title().trim(), request.description(), project);
        task.setStatus(request.status() == null ? TaskStatus.TODO : request.status());
        task.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        task.setDueDate(request.dueDate());
        Task saved = tasks.save(task);
        return ResponseEntity.created(URI.create("/api/tasks/" + saved.getId()))
                .body(TaskResponse.from(saved));
    }

    private Project requireOwned(Long projectId) {
        Long ownerId = currentUser.require().getId();
        return projects.findByIdAndOwnerId(projectId, ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Project not found"));
    }

    private ProjectResponse toResponse(Project project) {
        long done = tasks.countByProjectIdAndStatus(project.getId(), TaskStatus.DONE);
        long open = tasks.countByProjectIdAndStatus(project.getId(), TaskStatus.TODO)
                + tasks.countByProjectIdAndStatus(project.getId(), TaskStatus.IN_PROGRESS);
        return new ProjectResponse(project.getId(), project.getName(), project.getDescription(),
                project.getCreatedAt(), open, done);
    }
}
