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
public class EmployeeEvent implements Serializable {
    @Builder.Default
    private String eventId = UUID.randomUUID().toString();
    private Long id;
    private String name;
    private String email;
    private String departmentName;
    private String eventType; // "CREATED", "UPDATED", "DELETED"
    @Builder.Default
    private Instant timestamp = Instant.now();

    public EmployeeEvent(Long id, String name, String email, String departmentName, String eventType) {
        this.eventId = UUID.randomUUID().toString();
        this.id = id;
        this.name = name;
        this.email = email;
        this.departmentName = departmentName;
        this.eventType = eventType;
        this.timestamp = Instant.now();
    }
}
