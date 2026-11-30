package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ManufacturerServiceImplTest {

    @Mock
    private ManufacturerRepository manufacturerRepository;

    @Mock
    private ApplianceRepository applianceRepository;

    private ManufacturerServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapper mapper = new MapperConfig().modelMapper();
        service = new ManufacturerServiceImpl(manufacturerRepository, applianceRepository, mapper);
    }

    @Test
    void findAllReturnsSortedList() {
        when(manufacturerRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(new Manufacturer(1L, "Acer"), new Manufacturer(2L, "Bosch")));

        List<ManufacturerDto> result = service.findAll();

        assertEquals(2, result.size());
        assertEquals("Acer", result.get(0).getName());
    }

    @Test
    void searchByNameReturnsMatchingPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(manufacturerRepository.findByNameContainingIgnoreCase("Sam", pageable))
                .thenReturn(new PageImpl<>(List.of(new Manufacturer(1L, "Samsung"))));

        Page<ManufacturerDto> page = service.searchByName(" Sam ", pageable);

        assertEquals(1, page.getTotalElements());
        assertEquals("Samsung", page.getContent().get(0).getName());
    }

    @Test
    void searchByNameWithBlankKeywordDelegatesToFindAllPage() {
        PageRequest pageable = PageRequest.of(0, 10);
        when(manufacturerRepository.findAll(pageable))
                .thenReturn(new PageImpl<>(List.of(new Manufacturer(1L, "Samsung"), new Manufacturer(2L, "Bosch"))));

        Page<ManufacturerDto> page = service.searchByName("   ", pageable);

        assertEquals(2, page.getTotalElements());
        verify(manufacturerRepository).findAll(pageable);
        verify(manufacturerRepository, never()).findByNameContainingIgnoreCase(any(), any());
    }

    @Test
    void findByIdReturnsMappedManufacturer() {
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(new Manufacturer(1L, "Samsung")));

        ManufacturerDto result = service.findById(1L);

        assertEquals(1L, result.getId());
        assertEquals("Samsung", result.getName());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(manufacturerRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void createSavesUniqueManufacturer() {
        ManufacturerDto dto = ManufacturerDto.builder().name("  Sony  ").build();
        when(manufacturerRepository.existsByNameIgnoreCase("Sony")).thenReturn(false);
        when(manufacturerRepository.save(any(Manufacturer.class))).thenReturn(new Manufacturer(10L, "Sony"));

        ManufacturerDto created = service.create(dto);

        assertEquals(10L, created.getId());
        assertEquals("Sony", created.getName());
    }

    @Test
    void createThrowsOnDuplicateName() {
        ManufacturerDto dto = ManufacturerDto.builder().name("Samsung").build();
        when(manufacturerRepository.existsByNameIgnoreCase("Samsung")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.create(dto));
        verify(manufacturerRepository, never()).save(any());
    }

    @Test
    void updateUpdatesNameWhenUnique() {
        Manufacturer existing = new Manufacturer(1L, "Old");
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(manufacturerRepository.existsByNameIgnoreCaseAndIdNot("NewName", 1L)).thenReturn(false);
        when(manufacturerRepository.save(any(Manufacturer.class))).thenReturn(new Manufacturer(1L, "NewName"));

        ManufacturerDto updated = service.update(1L, ManufacturerDto.builder().name("NewName").build());

        assertEquals("NewName", updated.getName());
    }

    @Test
    void updateThrowsOnDuplicateName() {
        Manufacturer existing = new Manufacturer(1L, "Old");
        when(manufacturerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(manufacturerRepository.existsByNameIgnoreCaseAndIdNot("Samsung", 1L)).thenReturn(true);

        assertThrows(DuplicateResourceException.class,
                () -> service.update(1L, ManufacturerDto.builder().name(" Samsung ").build()));
        verify(manufacturerRepository, never()).save(any());
    }

    @Test
    void deleteByIdThrowsWhenMissing() {
        when(manufacturerRepository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));
        verify(manufacturerRepository, never()).deleteById(any());
    }

    @Test
    void deleteByIdBlocksWhenReferencedByAppliances() {
        when(manufacturerRepository.existsById(1L)).thenReturn(true);
        when(applianceRepository.existsByManufacturerId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.deleteById(1L));
        verify(manufacturerRepository, never()).deleteById(any());
    }

    @Test
    void deleteByIdDeletesUnreferencedManufacturer() {
        when(manufacturerRepository.existsById(1L)).thenReturn(true);
        when(applianceRepository.existsByManufacturerId(1L)).thenReturn(false);

        service.deleteById(1L);

        verify(manufacturerRepository).deleteById(1L);
    }
}
