package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplianceFilterDto {
    private String q;
    private Category category;
    private PowerType powerType;
    private Long manufacturerId;

    @DecimalMin(value = "0.00", message = "{validation.filter.minPrice.min}")
    private BigDecimal minPrice;

    @DecimalMin(value = "0.00", message = "{validation.filter.maxPrice.min}")
    private BigDecimal maxPrice;

    @Min(value = 0, message = "{validation.filter.page.min}")
    @Builder.Default
    private int page = 0;

    @Min(value = 1, message = "{validation.filter.size.min}")
    @Max(value = 100, message = "{validation.filter.size.max}")
    @Builder.Default
    private int size = 10;

    @Builder.Default
    private String sortBy = "id";

    @Builder.Default
    private String sortDir = "desc";
}
