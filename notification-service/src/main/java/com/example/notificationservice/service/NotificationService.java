package com.example.notificationservice.service;

import com.example.notificationservice.dto.NotificationRequest;
import com.example.notificationservice.dto.NotificationResponse;
import com.example.notificationservice.exception.ResourceNotFoundException;
import com.example.notificationservice.model.NotificationLog;
import com.example.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationResponse sendNotification(NotificationRequest request) {
        log.info("Đang xử lý gửi thông báo đến: {}, Tiêu đề: {}", request.getRecipient(), request.getSubject());

        NotificationLog logEntry = new NotificationLog();
        logEntry.setRecipient(request.getRecipient());
        logEntry.setSubject(request.getSubject());
        logEntry.setMessage(request.getMessage());
        logEntry.setType(request.getType() != null ? request.getType() : "GENERAL");

        NotificationLog savedLog = notificationRepository.save(logEntry);

        log.info("Đã gửi và lưu nhật ký thông báo thành công với ID: {}", savedLog.getId());

        return mapToResponse(savedLog, "SENT");
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getAllNotifications() {
        return notificationRepository.findAll().stream()
                .map(log -> mapToResponse(log, "DELIVERED"))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public NotificationResponse getNotificationById(Long id) {
        NotificationLog notificationLog = notificationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhật ký thông báo với ID: " + id));
        return mapToResponse(notificationLog, "DELIVERED");
    }

    private NotificationResponse mapToResponse(NotificationLog log, String status) {
        return new NotificationResponse(
                log.getId(),
                log.getRecipient(),
                log.getSubject(),
                log.getMessage(),
                log.getType(),
                log.getCreatedAt(),
                status
        );
    }
}
