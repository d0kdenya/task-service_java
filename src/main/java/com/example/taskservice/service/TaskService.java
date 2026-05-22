package com.example.taskservice.service;

import com.example.taskservice.dto.AssignTaskRequest;
import com.example.taskservice.dto.ChangeTaskStatusRequest;
import com.example.taskservice.dto.CreateTaskRequest;
import com.example.taskservice.dto.TaskResponse;
import com.example.taskservice.entity.Task;
import com.example.taskservice.entity.User;
import com.example.taskservice.event.TaskEvent;
import com.example.taskservice.event.TaskEventType;
import com.example.taskservice.exception.NotFoundException;
import com.example.taskservice.repository.TaskRepository;
import com.example.taskservice.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final TaskEventProducer taskEventProducer;

    public TaskService(
            TaskRepository taskRepository,
            UserRepository userRepository,
            TaskEventProducer taskEventProducer
    ) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.taskEventProducer = taskEventProducer;
    }

    @Transactional(readOnly = true)
    public Page<TaskResponse> getTasks(Pageable pageable) {
        return taskRepository.findAll(pageable)
                .map(TaskResponse::fromEntity);
    }

    @Transactional(readOnly = true)
    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findWithAssigneeById(id)
                .orElseThrow(() -> new NotFoundException("Task not found by id: " + id));

        return TaskResponse.fromEntity(task);
    }

    @Transactional
    public TaskResponse createTask(CreateTaskRequest request) {
        User assignee = null;

        if (request.assigneeId() != null) {
            assignee = userRepository.findById(request.assigneeId())
                    .orElseThrow(() -> new NotFoundException("User not found by id: " + request.assigneeId()));
        }

        Task task = new Task(
                request.name(),
                request.description(),
                assignee
        );

        Task savedTask = taskRepository.save(task);

        taskEventProducer.send(toEvent(TaskEventType.TASK_CREATED, savedTask));

        return TaskResponse.fromEntity(savedTask);
    }

    @Transactional
    public TaskResponse assignTask(Long taskId, AssignTaskRequest request) {
        Task task = taskRepository.findWithAssigneeById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found by id: " + taskId));

        User assignee = userRepository.findById(request.assigneeId())
                .orElseThrow(() -> new NotFoundException("User not found by id: " + request.assigneeId()));

        task.assignTo(assignee);

        Task savedTask = taskRepository.save(task);

        taskEventProducer.send(toEvent(TaskEventType.TASK_ASSIGNED, savedTask));

        return TaskResponse.fromEntity(savedTask);
    }

    @Transactional
    public TaskResponse changeStatus(Long taskId, ChangeTaskStatusRequest request) {
        Task task = taskRepository.findWithAssigneeById(taskId)
                .orElseThrow(() -> new NotFoundException("Task not found by id: " + taskId));

        task.changeStatus(request.status());

        Task savedTask = taskRepository.save(task);

        return TaskResponse.fromEntity(savedTask);
    }

    private TaskEvent toEvent(TaskEventType eventType, Task task) {
        User assignee = task.getAssignee();

        return new TaskEvent(
                eventType,
                task.getId(),
                task.getName(),
                assignee == null ? null : assignee.getId(),
                assignee == null ? null : assignee.getEmail(),
                task.getStatus(),
                Instant.now()
        );
    }
}