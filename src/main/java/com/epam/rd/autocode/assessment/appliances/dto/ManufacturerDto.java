package com.epam.rd.autocode.assessment.appliances.dto;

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
public class ManufacturerDto {

    private Long id;

    @NotBlank(message = "{validation.manufacturer.name.notBlank}")
    @Size(min = 2, max = 100, message = "{validation.manufacturer.name.size}")
    private String name;
}
