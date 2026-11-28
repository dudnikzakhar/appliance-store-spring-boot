package com.epam.rd.autocode.assessment.appliances.config;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderDto;
import com.epam.rd.autocode.assessment.appliances.dto.OrderRowDto;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.OrderRow;
import com.epam.rd.autocode.assessment.appliances.model.Orders;
import org.modelmapper.Converter;
import org.modelmapper.ModelMapper;
import org.modelmapper.convention.MatchingStrategies;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Configuration
public class MapperConfig {

    @Bean
    public ModelMapper modelMapper() {
        ModelMapper mapper = new ModelMapper();
        mapper.getConfiguration()
                .setMatchingStrategy(MatchingStrategies.STRICT)
                .setFieldMatchingEnabled(true)
                .setSkipNullEnabled(true);

        configureApplianceMappings(mapper);
        configureOrderRowMappings(mapper);
        configureOrderMappings(mapper);

        return mapper;
    }

    private void configureApplianceMappings(ModelMapper mapper) {
        mapper.typeMap(Appliance.class, ApplianceDto.class)
                .addMappings(m -> {
                    m.map(src -> src.getManufacturer().getId(), ApplianceDto::setManufacturerId);
                    m.map(src -> src.getManufacturer().getName(), ApplianceDto::setManufacturerName);
                });

        mapper.typeMap(ApplianceDto.class, Appliance.class)
                .addMappings(m -> m.skip(Appliance::setManufacturer));

        mapper.typeMap(Appliance.class, ApplianceFormDto.class)
                .addMappings(m -> m.map(src -> src.getManufacturer().getId(), ApplianceFormDto::setManufacturerId));

        mapper.typeMap(ApplianceFormDto.class, Appliance.class)
                .addMappings(m -> m.skip(Appliance::setManufacturer));
    }

    private void configureOrderRowMappings(ModelMapper mapper) {
        mapper.typeMap(OrderRow.class, OrderRowDto.class)
                .addMappings(m -> {
                    m.map(src -> src.getAppliance().getId(), OrderRowDto::setApplianceId);
                    m.map(src -> src.getAppliance().getName(), OrderRowDto::setApplianceName);
                    m.map(src -> src.getAppliance().getPrice(), OrderRowDto::setAppliancePrice);
                });

        mapper.typeMap(OrderRowDto.class, OrderRow.class)
                .addMappings(m -> m.skip(OrderRow::setAppliance));
    }

    private void configureOrderMappings(ModelMapper mapper) {
        Converter<Set<OrderRow>, List<OrderRowDto>> rowsConverter = ctx -> {
            Set<OrderRow> source = ctx.getSource();
            if (source == null || source.isEmpty()) {
                return new ArrayList<>();
            }
            return source.stream()
                    .map(row -> mapper.map(row, OrderRowDto.class))
                    .toList();
        };

        Converter<Set<OrderRow>, BigDecimal> totalAmountConverter = ctx -> {
            Set<OrderRow> source = ctx.getSource();
            if (source == null || source.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return source.stream()
                    .map(OrderRow::getAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        };

        mapper.typeMap(Orders.class, OrderDto.class)
                .addMappings(m -> {
                    m.map(src -> src.getClient().getId(), OrderDto::setClientId);
                    m.map(src -> src.getClient().getName(), OrderDto::setClientName);
                    m.map(src -> src.getEmployee().getId(), OrderDto::setEmployeeId);
                    m.map(src -> src.getEmployee().getName(), OrderDto::setEmployeeName);
                    m.using(rowsConverter).map(Orders::getOrderRowSet, OrderDto::setOrderRows);
                    m.using(totalAmountConverter).map(Orders::getOrderRowSet, OrderDto::setTotalAmount);
                });

        mapper.typeMap(OrderDto.class, Orders.class)
                .addMappings(m -> {
                    m.skip(Orders::setClient);
                    m.skip(Orders::setEmployee);
                    m.skip(Orders::setOrderRowSet);
                });
    }
}
