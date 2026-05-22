package com.example.taskservice.dto;

import com.example.taskservice.entity.TaskStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeTaskStatusRequest(
    @NotNull(message = "Status is required")
    TaskStatus status
) {}