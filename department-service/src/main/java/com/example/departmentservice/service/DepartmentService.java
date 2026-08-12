package com.example.departmentservice.service;

import com.example.departmentservice.dto.DepartmentDto;
import com.example.departmentservice.event.DepartmentEvent;
import com.example.departmentservice.exception.BadRequestException;
import com.example.departmentservice.exception.ResourceNotFoundException;
import com.example.departmentservice.mapper.DepartmentMapper;
import com.example.departmentservice.model.Department;
import com.example.departmentservice.producer.DepartmentProducer;
import com.example.departmentservice.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class DepartmentService {
    private final DepartmentRepository departmentRepository;
    private final DepartmentMapper departmentMapper;
    private final DepartmentProducer departmentProducer;

    public DepartmentDto createDepartment(DepartmentDto departmentDto) {
        if (departmentRepository.existsByDepartmentName(departmentDto.getDepartmentName())) {
            throw new BadRequestException("Phòng ban với tên '" + departmentDto.getDepartmentName() + "' đã tồn tại!");
        }
        Department department = departmentMapper.mapToEntity(departmentDto);
        Department savedDepartment = departmentRepository.save(department);

        departmentProducer.sendDepartmentEvent(new DepartmentEvent(
                savedDepartment.getId(),
                savedDepartment.getDepartmentName(),
                savedDepartment.getDepartmentAddress(),
                "CREATED"
        ));

        return departmentMapper.mapToDto(savedDepartment);
    }

    @Transactional(readOnly = true)
    public List<DepartmentDto> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(departmentMapper::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public DepartmentDto getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng ban với ID: " + id));
        return departmentMapper.mapToDto(department);
    }

    @Transactional(readOnly = true)
    public DepartmentDto getDepartmentByName(String departmentName) {
        Department department = departmentRepository.findByDepartmentName(departmentName)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng ban với tên: " + departmentName));
        return departmentMapper.mapToDto(department);
    }

    public DepartmentDto updateDepartment(Long id, DepartmentDto departmentDto) {
        Department existingDepartment = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng ban với ID: " + id));

        if (!existingDepartment.getDepartmentName().equalsIgnoreCase(departmentDto.getDepartmentName()) &&
                departmentRepository.existsByDepartmentName(departmentDto.getDepartmentName())) {
            throw new BadRequestException("Tên phòng ban '" + departmentDto.getDepartmentName() + "' đã được sử dụng!");
        }

        existingDepartment.setDepartmentName(departmentDto.getDepartmentName());
        existingDepartment.setDepartmentAddress(departmentDto.getDepartmentAddress());

        Department updatedDepartment = departmentRepository.save(existingDepartment);

        departmentProducer.sendDepartmentEvent(new DepartmentEvent(
                updatedDepartment.getId(),
                updatedDepartment.getDepartmentName(),
                updatedDepartment.getDepartmentAddress(),
                "UPDATED"
        ));

        return departmentMapper.mapToDto(updatedDepartment);
    }

    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng ban với ID: " + id));
        departmentRepository.delete(department);

        departmentProducer.sendDepartmentEvent(new DepartmentEvent(
                id,
                department.getDepartmentName(),
                department.getDepartmentAddress(),
                "DELETED"
        ));
    }
}
