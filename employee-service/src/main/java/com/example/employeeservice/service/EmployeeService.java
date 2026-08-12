package com.example.employeeservice.service;

import com.example.employeeservice.client.DepartmentClient;
import com.example.employeeservice.dto.DepartmentDTO;
import com.example.employeeservice.dto.EmployeeRequest;
import com.example.employeeservice.dto.EmployeeResponse;
import com.example.employeeservice.event.EmployeeEvent;
import com.example.employeeservice.exception.BadRequestException;
import com.example.employeeservice.exception.ResourceNotFoundException;
import com.example.employeeservice.mapper.EmployeeMapper;
import com.example.employeeservice.model.DepartmentCache;
import com.example.employeeservice.model.Employee;
import com.example.employeeservice.producer.EmployeeProducer;
import com.example.employeeservice.repository.DepartmentCacheRepository;
import com.example.employeeservice.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentCacheRepository departmentCacheRepository;
    private final DepartmentClient departmentClient;
    private final EmployeeMapper employeeMapper;
    private final EmployeeProducer employeeProducer;

    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email '" + request.getEmail() + "' đã được sử dụng!");
        }

        DepartmentDTO departmentDto = fetchDepartment(request.getDepartmentName());
        if (departmentDto == null || "N/A".equals(departmentDto.getDepartmentAddress())) {
            throw new ResourceNotFoundException("Phòng ban '" + request.getDepartmentName() + "' không tồn tại trong hệ thống!");
        }

        Employee employee = employeeMapper.mapToEntity(request);
        Employee savedEmployee = employeeRepository.save(employee);

        // Bắn sự kiện Kafka thông báo tạo nhân viên mới thành công
        employeeProducer.sendEmployeeCreatedEvent(new EmployeeEvent(
                savedEmployee.getId(),
                savedEmployee.getName(),
                savedEmployee.getEmail(),
                savedEmployee.getDepartmentName(),
                "CREATED"
        ));

        return employeeMapper.mapToEmployeeResponse(savedEmployee, departmentDto);
    }

    @Transactional(readOnly = true)
    public List<EmployeeResponse>
    getAllEmployeesWithDepartment() {
        List<Employee> employees = employeeRepository.
                findAll();


        Map<String, DepartmentCache> cacheMap =
                departmentCacheRepository.findAll()
                        .stream()
                        .collect(Collectors.toMap(
                                DepartmentCache::getDepartmentName,
                                cache -> cache,
                                (existing, replacement) -> existing
                        ));


        return employees.stream().map(employee -> {
            DepartmentDTO departmentDto = null;
            String deptName = employee.getDepartmentName();

            if (deptName != null && !deptName.isBlank()) {
                DepartmentCache cache = cacheMap.
                        get(deptName);
                if (cache != null) {
                    departmentDto = new DepartmentDTO(cache.
                            getId(), cache.getDepartmentName(), cache.
                            getDepartmentAddress());
                } else {

                    departmentDto = fetchDepartment(deptName);
                }
            }

            return employeeMapper.
                    mapToEmployeeResponse(employee, departmentDto);
        }).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EmployeeResponse getEmployeeById(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));
        DepartmentDTO departmentDto = fetchDepartment(employee.getDepartmentName());
        return employeeMapper.mapToEmployeeResponse(employee, departmentDto);
    }

    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee existingEmployee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));

        if (employeeRepository.existsByEmailAndIdNot(request.getEmail(), id)) {
            throw new BadRequestException("Email '" + request.getEmail() + "' đã được sử dụng bởi nhân viên khác!");
        }

        DepartmentDTO departmentDto = fetchDepartment(request.getDepartmentName());
        if (departmentDto == null || "N/A".equals(departmentDto.getDepartmentAddress())) {
            throw new ResourceNotFoundException("Phòng ban '" + request.getDepartmentName() + "' không tồn tại!");
        }

        existingEmployee.setName(request.getName());
        existingEmployee.setEmail(request.getEmail());
        existingEmployee.setDepartmentName(request.getDepartmentName());

        Employee updatedEmployee = employeeRepository.save(existingEmployee);
        return employeeMapper.mapToEmployeeResponse(updatedEmployee, departmentDto);
    }

    public void deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy nhân viên với ID: " + id));
        employeeRepository.delete(employee);
    }

    private DepartmentDTO fetchDepartment(String departmentName) {
        if (departmentName == null || departmentName.isBlank()) {
            return null;
        }

        // Ưu tiên đọc từ Cache Local (được đồng bộ qua Kafka)
        return departmentCacheRepository.findByDepartmentName(departmentName)
                .map(cache -> new DepartmentDTO(cache.getId(), cache.getDepartmentName(), cache.getDepartmentAddress()))
                .orElseGet(() -> {
                    // Nếu cache local chưa có, fallback tạm sang gọi Feign HTTP Client
                    try {
                        log.info("Cache miss cho phòng ban '{}', gọi Feign Client...", departmentName);
                        DepartmentDTO dto = departmentClient.getDepartmentByName(departmentName);

                        // BỔ SUNG: Nếu lấy từ Feign Client thành công, lưu lại vào Local Cache DB
                        if (dto != null && dto.getId() != null) {
                            DepartmentCache cache = new DepartmentCache(
                                    dto.getId(),
                                    dto.getDepartmentName(),
                                    dto.getDepartmentAddress()
                            );
                            departmentCacheRepository.save(cache);
                            log.info("Đã cập nhật phòng ban '{}' vào local cache từ Feign Client", departmentName);
                        }

                        return dto;
                    } catch (Exception e) {
                        log.warn("Không thể lấy thông tin phòng ban '{}': {}", departmentName, e.getMessage());
                        return new DepartmentDTO(null, departmentName, "N/A");
                    }
                });
    }
}
