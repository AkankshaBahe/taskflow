package com.akanksha.taskflow.repo;

import com.akanksha.taskflow.domain.Project;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    List<Project> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    /**
     * Lookup always includes the owner id, so another user's project behaves
     * exactly like a project that does not exist.
     */
    Optional<Project> findByIdAndOwnerId(Long id, Long ownerId);
}
