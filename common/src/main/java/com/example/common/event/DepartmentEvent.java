package com.example.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DepartmentEvent implements Serializable {
    @Builder.Default
    private String eventId = UUID.randomUUID().toString();
    private Long id;
    private String departmentName;
    private String departmentAddress;
    private String eventType; // "CREATED", "UPDATED", "DELETED"
    @Builder.Default
    private Instant timestamp = Instant.now();

    public DepartmentEvent(Long id, String departmentName, String departmentAddress, String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.id = id;
        this.departmentName = departmentName;
        this.departmentAddress = departmentAddress;
        this.eventType = eventType;
        this.timestamp = Instant.now();
    }
}