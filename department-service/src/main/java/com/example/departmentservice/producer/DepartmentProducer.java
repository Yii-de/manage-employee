package com.example.departmentservice.producer;

import com.example.departmentservice.event.DepartmentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentProducer {

    private final KafkaTemplate<String, DepartmentEvent> kafkaTemplate;

    public void sendDepartmentEvent(DepartmentEvent event) {
        log.info("Phát sự kiện Kafka từ department-service: {}", event);
        kafkaTemplate.send("department-events", String.valueOf(event.getId()), event);
    }
}
