package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.aspect.Loggable;
import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Manufacturer;
import com.epam.rd.autocode.assessment.appliances.repository.ApplianceRepository;
import com.epam.rd.autocode.assessment.appliances.repository.ManufacturerRepository;
import com.epam.rd.autocode.assessment.appliances.service.ManufacturerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ManufacturerServiceImpl implements ManufacturerService {

    private final ManufacturerRepository manufacturerRepository;
    private final ApplianceRepository applianceRepository;
    private final ModelMapper modelMapper;

    @Override
    public List<ManufacturerDto> findAll() {
        return manufacturerRepository.findAllByOrderByNameAsc().stream()
                .map(manufacturer -> modelMapper.map(manufacturer, ManufacturerDto.class))
                .toList();
    }

    @Override
    public Page<ManufacturerDto> findAll(Pageable pageable) {
        return manufacturerRepository.findAll(pageable)
                .map(manufacturer -> modelMapper.map(manufacturer, ManufacturerDto.class));
    }

    @Override
    public Page<ManufacturerDto> searchByName(String keyword, Pageable pageable) {
        if (!StringUtils.hasText(keyword)) {
            return findAll(pageable);
        }
        return manufacturerRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable)
                .map(manufacturer -> modelMapper.map(manufacturer, ManufacturerDto.class));
    }

    @Override
    public ManufacturerDto findById(Long id) {
        Manufacturer manufacturer = getManufacturerOrThrow(id);
        return modelMapper.map(manufacturer, ManufacturerDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ManufacturerDto create(ManufacturerDto dto) {
        String normalizedName = dto.getName().trim();
        if (manufacturerRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new DuplicateResourceException("Manufacturer with name '" + normalizedName + "' already exists");
        }

        Manufacturer manufacturer = Manufacturer.builder()
                .name(normalizedName)
                .build();
        Manufacturer saved = manufacturerRepository.save(manufacturer);
        return modelMapper.map(saved, ManufacturerDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public ManufacturerDto update(Long id, ManufacturerDto dto) {
        Manufacturer manufacturer = getManufacturerOrThrow(id);
        String normalizedName = dto.getName().trim();
        if (manufacturerRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new DuplicateResourceException("Manufacturer with name '" + normalizedName + "' already exists");
        }

        manufacturer.setName(normalizedName);
        Manufacturer saved = manufacturerRepository.save(manufacturer);
        return modelMapper.map(saved, ManufacturerDto.class);
    }

    @Override
    @Transactional
    @Loggable
    @PreAuthorize("hasAnyRole('EMPLOYEE', 'ADMIN')")
    public void deleteById(Long id) {
        if (!manufacturerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Manufacturer not found with id: " + id);
        }
        if (applianceRepository.existsByManufacturerId(id)) {
            throw new BusinessRuleException("Cannot delete manufacturer id=" + id + " because it is referenced by appliances");
        }
        manufacturerRepository.deleteById(id);
    }

    private Manufacturer getManufacturerOrThrow(Long id) {
        return manufacturerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Manufacturer not found with id: " + id));
    }
}
