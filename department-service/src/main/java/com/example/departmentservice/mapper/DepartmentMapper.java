package com.example.departmentservice.mapper;

import com.example.departmentservice.dto.DepartmentDto;
import com.example.departmentservice.model.Department;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DepartmentMapper {

    // MapStruct tự động khớp các trường trùng tên: departmentName, departmentAddress
    DepartmentDto mapToDto(Department department);
    @Mapping(target = "id", ignore = true)
    Department mapToEntity(DepartmentDto departmentDto);
}