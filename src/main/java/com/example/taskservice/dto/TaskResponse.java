package com.example.taskservice.dto;

import com.example.taskservice.entity.Task;
import com.example.taskservice.entity.TaskStatus;
import com.example.taskservice.entity.User;

import java.time.Instant;

public record TaskResponse(
    Long id,
    String name,
    UserResponse assignee,
    String description,
    TaskStatus status,
    Instant createdAt,
    Instant updatedAt
) {

    public static TaskResponse fromEntity(Task task) {
        User assignee = task.getAssignee();

        return new TaskResponse(
            task.getId(),
            task.getName(),
            assignee == null ? null : UserResponse.fromEntity(assignee),
            task.getDescription(),
            task.getStatus(),
            task.getCreatedAt(),
            task.getUpdatedAt()
        );
    }
}