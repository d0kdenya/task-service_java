package com.example.taskservice.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateTaskRequest(
    @NotBlank(message = "Task name is required")
    String name,

    String description,

    Long assigneeId
) {}