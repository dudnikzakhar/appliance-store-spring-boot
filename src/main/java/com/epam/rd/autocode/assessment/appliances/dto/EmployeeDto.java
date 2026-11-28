package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDto {
    private Long id;

    @NotBlank(message = "{validation.employee.name.notBlank}")
    @Size(min = 2, max = 100, message = "{validation.employee.name.size}")
    private String name;

    @NotBlank(message = "{validation.employee.email.notBlank}")
    @Email(message = "{validation.employee.email.format}")
    @Size(max = 150, message = "{validation.employee.email.size}")
    private String email;

    @NotBlank(message = "{validation.employee.department.notBlank}")
    @Size(min = 2, max = 100, message = "{validation.employee.department.size}")
    private String department;
}