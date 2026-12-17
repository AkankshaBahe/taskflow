package com.akanksha.taskflow.config;

import com.akanksha.taskflow.domain.Project;
import com.akanksha.taskflow.domain.Task;
import com.akanksha.taskflow.domain.TaskPriority;
import com.akanksha.taskflow.domain.TaskStatus;
import com.akanksha.taskflow.domain.User;
import com.akanksha.taskflow.repo.ProjectRepository;
import com.akanksha.taskflow.repo.TaskRepository;
import com.akanksha.taskflow.repo.UserRepository;
import java.time.LocalDate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates one demo account so the live demo is not an empty page. It runs only
 * when the database has no users yet, and can be switched off with
 * SEED_DEMO_DATA=false.
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository users;
    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final PasswordEncoder encoder;
    private final boolean enabled;

    public DemoDataSeeder(
            UserRepository users,
            ProjectRepository projects,
            TaskRepository tasks,
            PasswordEncoder encoder,
            @Value("${app.seed.enabled:true}") boolean enabled) {
        this.users = users;
        this.projects = projects;
        this.tasks = tasks;
        this.encoder = encoder;
        this.enabled = enabled;
    }

    @Override
    public void run(String... args) {
        if (!enabled || users.count() > 0) {
            return;
        }
        User demo = users.save(new User("demo@taskflow.dev", "Demo User",
                encoder.encode("demo1234")));

        Project website = projects.save(new Project("Website redesign",
                "Marketing site refresh before the launch", demo));
        Project api = projects.save(new Project("API cleanup",
                "Reduce duplication in the reporting endpoints", demo));

        tasks.save(task(website, "Write the landing page copy", TaskStatus.DONE, TaskPriority.MEDIUM));
        tasks.save(task(website, "Build the pricing page", TaskStatus.IN_PROGRESS, TaskPriority.HIGH));
        tasks.save(task(website, "Check contrast ratios", TaskStatus.TODO, TaskPriority.LOW));
        tasks.save(task(api, "Add pagination to the report endpoint", TaskStatus.TODO, TaskPriority.HIGH));
        tasks.save(task(api, "Write integration tests for exports", TaskStatus.TODO, TaskPriority.MEDIUM));
    }

    private Task task(Project project, String title, TaskStatus status, TaskPriority priority) {
        Task task = new Task(title, null, project);
        task.setStatus(status);
        task.setPriority(priority);
        task.setDueDate(LocalDate.now().plusDays(7));
        return task;
    }
}
