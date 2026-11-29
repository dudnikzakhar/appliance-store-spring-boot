package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ManufacturerDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ManufacturerService {

    List<ManufacturerDto> findAll();

    Page<ManufacturerDto> findAll(Pageable pageable);

    Page<ManufacturerDto> searchByName(String keyword, Pageable pageable);

    ManufacturerDto findById(Long id);

    ManufacturerDto create(ManufacturerDto dto);

    ManufacturerDto update(Long id, ManufacturerDto dto);

    void deleteById(Long id);
}
