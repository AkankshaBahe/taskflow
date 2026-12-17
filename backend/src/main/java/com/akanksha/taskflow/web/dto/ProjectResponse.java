package com.akanksha.taskflow.web.dto;

import com.akanksha.taskflow.domain.Project;
import java.time.Instant;

public record ProjectResponse(
        Long id,
        String name,
        String description,
        Instant createdAt,
        long openTasks,
        long doneTasks) {
}
