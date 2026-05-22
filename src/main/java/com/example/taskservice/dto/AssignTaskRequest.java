package com.example.taskservice.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTaskRequest(
    @NotNull(message = "Assignee id is required")
    Long assigneeId
) {}