package com.example.taskservice.event;

import com.example.taskservice.entity.TaskStatus;

import java.time.Instant;

public record TaskEvent(
        TaskEventType type,
        Long taskId,
        String taskName,
        Long assigneeId,
        String assigneeEmail,
        TaskStatus status,
        Instant occurredAt
) {}