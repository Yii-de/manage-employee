package com.example.employeeservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "department_cache")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentCache {
    @Id
    private Long id;
    private String departmentName;
    private String departmentAddress;
}
