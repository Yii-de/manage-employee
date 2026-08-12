package com.example.employeeservice.producer;

import com.example.employeeservice.event.EmployeeEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeProducer {

    private final KafkaTemplate<String, EmployeeEvent> kafkaTemplate;

    public void sendEmployeeCreatedEvent(EmployeeEvent
                                                 event) {
        kafkaTemplate.send("employee-events", String.
                        valueOf(event.getId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Lỗi gửi Kafka: {}",
                                ex.getMessage());
                    }
                });
    }

}
