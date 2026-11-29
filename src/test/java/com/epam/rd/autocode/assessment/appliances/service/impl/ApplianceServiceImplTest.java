package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApplianceServiceImplTest {

    @Mock
    private ApplianceRepository applianceRepository;

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @Mock
    private ApplianceInOrderRepository applianceInOrderRepository;

    private ApplianceServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ApplianceServiceImpl(
                applianceRepository,
                manufacturerRepository,
                applianceInOrderRepository,
                new MapperConfig().modelMapper()
        );
    }

    @Test
    void findAllWithInvalidPriceRangeThrowsBusinessRuleException() {
        ApplianceFilterDto filter = ApplianceFilterDto.builder()
                .minPrice(new BigDecimal("500"))
                .maxPrice(new BigDecimal("100"))
                .build();

        assertThrows(BusinessRuleException.class, () -> service.findAll(filter));
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllWithFilterReturnsMappedPage() {
        Appliance appliance = sampleAppliance();
        when(applianceRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(appliance)));

        Page<ApplianceDto> page = service.findAll(ApplianceFilterDto.builder().q("Claw").build());

        assertEquals(1, page.getTotalElements());
        assertEquals("Samsung", page.getContent().get(0).getManufacturerName());
    }

    @Test
    void createMapsAndSavesAppliance() {
        Manufacturer manufacturer = new Manufacturer(1L, "Samsung");
        ApplianceFormDto form = ApplianceFormDto.builder()
                .name("Washer")
                .category(Category.BIG)
                .model("W-100")
                .manufacturerId(1L)
                .powerType(PowerType.AC220)
                .characteristic("Quiet")
                .description("Front load")
                .power(1500)
                .price(new BigDecimal("499.99"))
                .build();

        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(manufacturer));
        when(applianceRepository.save(any(Appliance.class))).thenAnswer(inv -> {
            Appliance saved = inv.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        ApplianceDto created = service.create(form);

        assertEquals(5L, created.getId());
        assertEquals(1L, created.getManufacturerId());
        assertEquals("Samsung", created.getManufacturerName());
    }

    @Test
    void deleteByIdBlocksWhenUsedInOrder() {
        when(applianceRepository.existsById(1L)).thenReturn(true);
        when(applianceInOrderRepository.existsByApplianceId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.deleteById(1L));
        verify(applianceRepository, never()).deleteById(any());
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        when(applianceRepository.findDetailedById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    private Appliance sampleAppliance() {
        return Appliance.builder()
                .id(1L)
                .name("Claw")
                .category(Category.BIG)
                .model("CL-600")
                .manufacturer(new Manufacturer(1L, "Samsung"))
                .powerType(PowerType.ACCUMULATOR)
                .characteristic("Cordless")
                .description("Desc")
                .power(600)
                .price(new BigDecimal("199.99"))
                .build();
    }
}
