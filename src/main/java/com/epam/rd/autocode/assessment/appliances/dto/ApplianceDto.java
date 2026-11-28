package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplianceDto {

    private Long id;

    @NotBlank(message = "{validation.appliance.name.notBlank}")
    @Size(max = 200, message = "{validation.appliance.name.size}")
    private String name;

    @NotNull(message = "{validation.appliance.category.notNull}")
    private Category category;

    @NotBlank(message = "{validation.appliance.model.notBlank}")
    @Size(max = 100, message = "{validation.appliance.model.size}")
    private String model;

    @NotNull(message = "{validation.appliance.manufacturer.notNull}")
    private Long manufacturerId;

    private String manufacturerName;

    @NotNull(message = "{validation.appliance.powerType.notNull}")
    private PowerType powerType;

    @NotBlank(message = "{validation.appliance.characteristic.notBlank}")
    @Size(max = 200, message = "{validation.appliance.characteristic.size}")
    private String characteristic;

    @Size(max = 4000, message = "{validation.appliance.description.size}")
    private String description;

    @NotNull(message = "{validation.appliance.power.notNull}")
    @Positive(message = "{validation.appliance.power.positive}")
    private Integer power;

    @NotNull(message = "{validation.appliance.price.notNull}")
    @DecimalMin(value = "0.01", message = "{validation.appliance.price.min}")
    private BigDecimal price;
}
