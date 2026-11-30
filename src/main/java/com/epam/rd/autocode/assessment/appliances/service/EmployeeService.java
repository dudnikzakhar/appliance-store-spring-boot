package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeCreateDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    List<EmployeeDto> findAll();

    Page<EmployeeDto> findAll(Pageable pageable);

    Page<EmployeeDto> findAll(String keyword, String sortBy, String sortDir, Pageable pageable);

    EmployeeDto findById(Long id);

    EmployeeDto findByEmail(String email);

    EmployeeDto create(EmployeeCreateDto dto);

    EmployeeDto update(Long id, EmployeeDto dto);

    void deleteById(Long id);
}
