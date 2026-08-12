package com.example.employeeservice.consumer;

import com.example.employeeservice.event.DepartmentEvent;
import com.example.employeeservice.model.DepartmentCache;
import com.example.employeeservice.repository.DepartmentCacheRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class DepartmentConsumer {

    private final DepartmentCacheRepository departmentCacheRepository;

    @KafkaListener(topics = "department-events", groupId = "employee-group")
    @Transactional
    public void consumeDepartmentEvent(DepartmentEvent event) {
        log.info("Nhận sự kiện phòng ban từ Kafka trong employee-service: {}", event);

        if ("DELETED".equals(event.getEventType())) {
            departmentCacheRepository.deleteById(event.getId());
            log.info("Đã xóa cache phòng ban ID: {}", event.getId());
        } else {
            DepartmentCache cache = new DepartmentCache(
                    event.getId(),
                    event.getDepartmentName(),
                    event.getDepartmentAddress()
            );
            departmentCacheRepository.save(cache);
            log.info("Đã cập nhật cache phòng ban: {}", cache);
        }
    }
}
