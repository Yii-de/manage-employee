package com.example.employeeservice.repository;

import com.example.employeeservice.model.DepartmentCache;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DepartmentCacheRepository extends JpaRepository<DepartmentCache, Long> {
    Optional<DepartmentCache> findByDepartmentName(String departmentName);
}
