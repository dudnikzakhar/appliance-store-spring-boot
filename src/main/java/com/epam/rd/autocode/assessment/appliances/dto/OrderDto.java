package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    private Long id;

    @NotNull(message = "{validation.order.client.notNull}")
    private Long clientId;

    private String clientName;

    private Long employeeId;

    private String employeeName;

    @Builder.Default
    private Boolean approved = false;

    @Valid
    @Builder.Default
    private List<OrderRowDto> orderRows = new ArrayList<>();

    @Builder.Default
    private BigDecimal totalAmount = BigDecimal.ZERO;
}
