package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Appliance;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceInOrderRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ApplianceService;
import com.epam.rd.autocode.assessment.appliances.specification.ApplianceSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplianceServiceImpl implements ApplianceService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "category", "model", "powerType", "power", "price"
    );

    private final ApplianceRepository applianceRepository;
    private final ManufacturerRepository manufacturerRepository;
    private final ApplianceInOrderRepository applianceInOrderRepository;
    private final ModelMapper modelMapper;

    @Override
    public Page<ApplianceDto> findAll(ApplianceFilterDto filter) {
        ApplianceFilterDto effectiveFilter = filter != null ? filter : new ApplianceFilterDto();
        if (effectiveFilter.getMinPrice() != null
                && effectiveFilter.getMaxPrice() != null
                && effectiveFilter.getMinPrice().compareTo(effectiveFilter.getMaxPrice()) > 0) {
            throw new BusinessRuleException("Minimum price cannot be greater than maximum price");
        }

        Pageable pageable = buildPageable(effectiveFilter);
        return applianceRepository.findAll(ApplianceSpecification.fromFilter(effectiveFilter), pageable)
                .map(appliance -> modelMapper.map(appliance, ApplianceDto.class));
    }

    @Override
    public Page<ApplianceDto> findAll(Pageable pageable) {
        return applianceRepository.findAllByOrderByIdDesc(pageable)
                .map(appliance -> modelMapper.map(appliance, ApplianceDto.class));
    }

    @Override
    public List<ApplianceDto> findAllList() {
        return applianceRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(appliance -> modelMapper.map(appliance, ApplianceDto.class))
                .toList();
    }

    @Override
    public ApplianceDto findById(Long id) {
        Appliance appliance = getApplianceOrThrow(id);
        return modelMapper.map(appliance, ApplianceDto.class);
    }

    @Override
    public ApplianceFormDto findFormById(Long id) {
        Appliance appliance = getApplianceOrThrow(id);
        return modelMapper.map(appliance, ApplianceFormDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ApplianceDto create(ApplianceFormDto dto) {
        Manufacturer manufacturer = getManufacturerOrThrow(dto.getManufacturerId());
        Appliance appliance = modelMapper.map(dto, Appliance.class);
        appliance.setId(null);
        appliance.setManufacturer(manufacturer);

        Appliance saved = applianceRepository.save(appliance);
        return modelMapper.map(saved, ApplianceDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ApplianceDto update(Long id, ApplianceFormDto dto) {
        Appliance existing = getApplianceOrThrow(id);
        Manufacturer manufacturer = getManufacturerOrThrow(dto.getManufacturerId());

        modelMapper.map(dto, existing);
        existing.setId(id);
        existing.setManufacturer(manufacturer);

        Appliance saved = applianceRepository.save(existing);
        return modelMapper.map(saved, ApplianceDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public void deleteById(Long id) {
        if (!applianceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Appliance not found with id: " + id);
        }
        if (applianceInOrderRepository.existsByApplianceId(id)) {
            throw new BusinessRuleException("Cannot delete appliance id=" + id + " because it is part of an existing order");
        }
        applianceRepository.deleteById(id);
    }

    private Appliance getApplianceOrThrow(Long id) {
        return applianceRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appliance not found with id: " + id));
    }

    private Manufacturer getManufacturerOrThrow(Long manufacturerId) {
        return manufacturerRepository.findById(manufacturerId)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer not found with id: " + manufacturerId));
    }

    private Pageable buildPageable(ApplianceFilterDto filter) {
        int page = Math.max(0, filter.getPage());
        int size = filter.getSize() < 1 ? 10 : Math.min(filter.getSize(), 100);
        String sortBy = ALLOWED_SORT_FIELDS.contains(filter.getSortBy()) ? filter.getSortBy() : "id";
        Sort.Direction direction = "asc".equalsIgnoreCase(filter.getSortDir())
                ? Sort.Direction.ASC
                : Sort.Direction.DESC;
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
