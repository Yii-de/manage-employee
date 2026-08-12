package com.example.employeeservice.client;

import com.example.employeeservice.dto.DepartmentDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "department-service")
public interface DepartmentClient {
    @GetMapping("/api/departments/{id}")
    DepartmentDTO getDepartmentById(@PathVariable("id") Long id);

    @GetMapping("/api/departments/name/{name}")
    DepartmentDTO getDepartmentByName(@PathVariable("name") String name);
}
