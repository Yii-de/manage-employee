package com.example.employeeservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeRequest {
    @NotBlank(message = "Tên không được để trống")
    private String name;

    @Email(message = "Sai định dạng email")
    @NotBlank(message = "Email không được để trống")
    private String email;

    @NotBlank(message = "Tên phòng ban không được để trống")
    private String departmentName;
}
