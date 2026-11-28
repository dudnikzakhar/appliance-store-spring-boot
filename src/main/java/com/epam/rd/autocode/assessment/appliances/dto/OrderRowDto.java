package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRowDto {

    private Long id;

    @NotNull(message = "{validation.orderRow.appliance.notNull}")
    private Long applianceId;

    private String applianceName;

    private BigDecimal appliancePrice;

    @NotNull(message = "{validation.orderRow.number.notNull}")
    @Positive(message = "{validation.orderRow.number.positive}")
    private Long number;

    private BigDecimal amount;
}
