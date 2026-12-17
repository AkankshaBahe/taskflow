package com.akanksha.taskflow.repo;

import com.akanksha.taskflow.domain.Task;
import com.akanksha.taskflow.domain.TaskStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProjectIdOrderByCreatedAtDesc(Long projectId);

    List<Task> findByProjectIdAndStatusOrderByCreatedAtDesc(Long projectId, TaskStatus status);

    Optional<Task> findByIdAndProjectOwnerId(Long id, Long ownerId);

    void deleteByProjectId(Long projectId);

    long countByProjectIdAndStatus(Long projectId, TaskStatus status);
}
