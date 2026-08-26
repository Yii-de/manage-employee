package com.example.common.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentDTO implements Serializable {
    private Long id;

    @NotBlank(message = "Tên phòng ban không được để trống")
    private String departmentName;

    private String departmentAddress;
}