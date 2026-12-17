package com.akanksha.taskflow.web.dto;

import com.akanksha.taskflow.domain.TaskPriority;
import com.akanksha.taskflow.domain.TaskStatus;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * Every field is optional: a PATCH sends only what changed. A null means
 * "leave it alone", which is why this is not the same record as TaskRequest.
 */
public record TaskUpdateRequest(
        @Size(max = 160) String title,
        @Size(max = 2000) String description,
        TaskStatus status,
        TaskPriority priority,
        LocalDate dueDate) {
}
