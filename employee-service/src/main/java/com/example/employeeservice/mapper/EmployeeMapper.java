package com.example.employeeservice.mapper;

import com.example.common.dto.DepartmentDTO;
import com.example.common.dto.EmployeeRequest;
import com.example.common.dto.EmployeeResponse;
import com.example.employeeservice.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {
    @Mapping(source = "employee.id", target = "id")
    @Mapping(source = "employee.departmentId", target = "departmentId")
    @Mapping(source = "departmentDto", target = "department")
    EmployeeResponse mapToEmployeeResponse(Employee employee, DepartmentDTO departmentDto);

    @Mapping(target = "id", ignore = true)
    Employee mapToEntity(EmployeeRequest employeeRequest);
}

