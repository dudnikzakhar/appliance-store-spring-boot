package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ApplianceDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFilterDto;
import com.epam.rd.autocode.assessment.appliances.dto.ApplianceFormDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ApplianceService {

    Page<ApplianceDto> findAll(ApplianceFilterDto filter);

    Page<ApplianceDto> findAll(Pageable pageable);

    List<ApplianceDto> findAllList();

    ApplianceDto findById(Long id);

    ApplianceFormDto findFormById(Long id);

    ApplianceDto create(ApplianceFormDto dto);

    ApplianceDto update(Long id, ApplianceFormDto dto);

    void deleteById(Long id);
}
