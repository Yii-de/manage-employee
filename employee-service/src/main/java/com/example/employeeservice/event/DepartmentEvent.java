package com.example.employeeservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentEvent {
    private Long id;
    private String departmentName;
    private String departmentAddress;
    private String eventType;
}
