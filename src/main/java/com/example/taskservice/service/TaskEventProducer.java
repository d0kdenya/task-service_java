package com.example.taskservice.service;

import com.example.taskservice.event.TaskEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class TaskEventProducer {

    private final KafkaTemplate<String, TaskEvent> kafkaTemplate;
    private final String topicName;

    public TaskEventProducer(
        KafkaTemplate<String, TaskEvent> kafkaTemplate,
        @Value("${app.kafka.task-events-topic}") String topicName
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.topicName = topicName;
    }

    public void send(TaskEvent event) {
        kafkaTemplate.send(topicName, String.valueOf(event.taskId()), event);
    }
}