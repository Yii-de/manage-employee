package com.example.notificationservice.consumer;

import com.example.notificationservice.dto.NotificationRequest;
import com.example.notificationservice.event.EmployeeEvent;
import com.example.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmployeeConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "employee-events", groupId = "notification-group")
    public void consumeEmployeeEvent(EmployeeEvent event) {
        log.info("Nhận sự kiện Kafka từ employee-service: {}", event);

        if ("CREATED".equals(event.getEventType())) {
            log.info("Tự động tạo thông báo chào mừng nhân viên mới: {}", event.getEmail());

            NotificationRequest request = new NotificationRequest(
                    event.getEmail(),
                    "Chào mừng nhân viên mới gia nhập!",
                    "Xin chào " + event.getName() + ", chào mừng bạn đã gia nhập phòng ban " + event.getDepartmentName() + "!",
                    "WELCOME_EMAIL"
            );

            notificationService.sendNotification(request);
        }
    }
}
