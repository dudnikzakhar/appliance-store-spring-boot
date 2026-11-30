package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.EmployeeCreateDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.EmployeeService;
import com.epam.rd.autocode.assessment.appliances.specification.EmployeeSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Override
    public List<EmployeeDto> findAll() {
        return employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(employee -> modelMapper.map(employee, EmployeeDto.class))
                .toList();
    }

    @Override
    public Page<EmployeeDto> findAll(Pageable pageable) {
        return findAll(null, "id", "desc", pageable);
    }

    @Override
    public Page<EmployeeDto> findAll(String keyword, String sortBy, String sortDir, Pageable pageable) {
        String field = "department".equalsIgnoreCase(sortBy) ? "department" : "id";
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort sort = "department".equals(field)
                ? Sort.by(direction, "department").and(Sort.by(Sort.Direction.ASC, "id"))
                : Sort.by(direction, "id");
        Pageable effectivePageable = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
        return employeeRepository.findAll(EmployeeSpecification.hasKeyword(keyword), effectivePageable)
                .map(employee -> modelMapper.map(employee, EmployeeDto.class));
    }

    @Override
    public EmployeeDto findById(Long id) {
        Employee employee = getEmployeeOrThrow(id);
        return modelMapper.map(employee, EmployeeDto.class);
    }

    @Override
    public EmployeeDto findByEmail(String email) {
        Employee employee = employeeRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with email: " + email));
        return modelMapper.map(employee, EmployeeDto.class);
    }

    @Override
    @Transactional
    public EmployeeDto create(EmployeeCreateDto dto) {
        if (!Objects.equals(dto.getPassword(), dto.getConfirmPassword())) {
            throw new BusinessRuleException("Password and confirmation password do not match");
        }

        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("User with email '" + normalizedEmail + "' already exists");
        }

        Employee employee = Employee.builder()
                .name(dto.getName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(dto.getPassword()))
                .department(dto.getDepartment().trim())
                .build();

        Employee saved = employeeRepository.save(employee);
        log.info("Created employee id={} email='{}'", saved.getId(), saved.getEmail());
        return modelMapper.map(saved, EmployeeDto.class);
    }

    @Override
    @Transactional
    public EmployeeDto update(Long id, EmployeeDto dto) {
        Employee existing = getEmployeeOrThrow(id);
        String normalizedEmail = dto.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("User with email '" + normalizedEmail + "' already exists");
        }

        existing.setName(dto.getName().trim());
        existing.setEmail(normalizedEmail);
        existing.setDepartment(dto.getDepartment().trim());

        Employee saved = employeeRepository.save(existing);
        log.info("Updated employee id={} email='{}'", saved.getId(), saved.getEmail());
        return modelMapper.map(saved, EmployeeDto.class);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found with id: " + id);
        }
        if (ordersRepository.existsByEmployeeId(id)) {
            throw new BusinessRuleException("Cannot delete employee id=" + id + " because they are assigned to existing orders");
        }
        employeeRepository.deleteById(id);
        log.info("Deleted employee id={}", id);
    }

    private Employee getEmployeeOrThrow(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }
}
