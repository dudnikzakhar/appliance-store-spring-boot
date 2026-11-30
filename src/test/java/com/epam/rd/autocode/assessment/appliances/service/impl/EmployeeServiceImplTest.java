package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeCreateDto;
import com.epam.rd.autocode.assessment.appliances.dto.EmployeeDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Employee;
import com.epam.rd.autocode.assessment.appliances.repository.EmployeeRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrdersRepository ordersRepository;

    private PasswordEncoder passwordEncoder;
    private EmployeeServiceImpl service;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        service = new EmployeeServiceImpl(
                employeeRepository,
                userRepository,
                ordersRepository,
                passwordEncoder,
                new MapperConfig().modelMapper()
        );
    }

    @Test
    void createEncodesPasswordWithBCrypt() {
        EmployeeCreateDto dto = EmployeeCreateDto.builder()
                .name("Bob")
                .email("bob@store.com")
                .password("StrongPass1!")
                .confirmPassword("StrongPass1!")
                .department("Sales")
                .build();

        when(userRepository.existsByEmailIgnoreCase("bob@store.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> {
            Employee e = inv.getArgument(0);
            e.setId(7L);
            return e;
        });

        EmployeeDto saved = service.create(dto);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertTrue(passwordEncoder.matches("StrongPass1!", captor.getValue().getPassword()));
        assertEquals(7L, saved.getId());
        assertEquals("Sales", saved.getDepartment());
    }

    @Test
    void createThrowsOnDuplicateEmail() {
        EmployeeCreateDto dto = EmployeeCreateDto.builder()
                .name("Bob")
                .email("bob@store.com")
                .password("StrongPass1!")
                .confirmPassword("StrongPass1!")
                .department("Sales")
                .build();

        when(userRepository.existsByEmailIgnoreCase("bob@store.com")).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.create(dto));
    }

    @Test
    void deleteByIdBlocksWhenAssignedToOrders() {
        when(employeeRepository.existsById(2L)).thenReturn(true);
        when(ordersRepository.existsByEmployeeId(2L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.deleteById(2L));
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllWithKeywordAndDepartmentSortAppliesRequestedSortAndFallback() {
        Employee employee = new Employee(3L, "Phobos", "phobos@gmail.com", "hashed", "Sales");
        when(employeeRepository.findAll(nullable(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee)));

        Page<EmployeeDto> deptResult = service.findAll("sales", "department", "asc", PageRequest.of(0, 10));
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(employeeRepository).findAll(any(Specification.class), pageableCaptor.capture());
        assertEquals(Sort.Direction.ASC, pageableCaptor.getValue().getSort().getOrderFor("department").getDirection());
        assertEquals(Sort.Direction.ASC, pageableCaptor.getValue().getSort().getOrderFor("id").getDirection());
        assertEquals(1, deptResult.getTotalElements());

        service.findAll(null, "invalidField", "desc", PageRequest.of(0, 10));
        verify(employeeRepository).findAll((Specification<Employee>) isNull(), pageableCaptor.capture());
        assertEquals(Sort.Direction.DESC, pageableCaptor.getValue().getSort().getOrderFor("id").getDirection());
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllListAndDefaultPageReturnMappedEmployees() {
        Employee employee = new Employee(3L, "Phobos", "phobos@gmail.com", "hashed", "Sales");
        when(employeeRepository.findAll(Sort.by(Sort.Direction.ASC, "name"))).thenReturn(List.of(employee));

        List<EmployeeDto> list = service.findAll();
        assertEquals(1, list.size());
        assertEquals("Phobos", list.get(0).getName());

        when(employeeRepository.findAll(nullable(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(employee)));

        Page<EmployeeDto> page = service.findAll(PageRequest.of(0, 10));
        assertEquals(1, page.getTotalElements());
    }

    @Test
    void findByIdAndFindByEmailReturnMappedEmployeeOrThrow() {
        Employee employee = new Employee(3L, "Phobos", "phobos@gmail.com", "hashed", "Sales");
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(employee));
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());
        when(employeeRepository.findByEmailIgnoreCase("phobos@gmail.com")).thenReturn(Optional.of(employee));
        when(employeeRepository.findByEmailIgnoreCase("missing@gmail.com")).thenReturn(Optional.empty());

        assertEquals("Phobos", service.findById(3L).getName());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));

        assertEquals(3L, service.findByEmail("phobos@gmail.com").getId());
        assertThrows(ResourceNotFoundException.class, () -> service.findByEmail("missing@gmail.com"));
    }

    @Test
    void createThrowsOnPasswordMismatch() {
        EmployeeCreateDto dto = EmployeeCreateDto.builder()
                .name("Bob")
                .email("bob@store.com")
                .password("StrongPass1!")
                .confirmPassword("Different1!")
                .department("Sales")
                .build();

        assertThrows(BusinessRuleException.class, () -> service.create(dto));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateUpdatesFieldsAndThrowsOnDuplicateEmail() {
        Employee existing = new Employee(3L, "Old", "old@store.com", "hashed", "Support");
        when(employeeRepository.findById(3L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("new@store.com", 3L)).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeDto updated = service.update(3L, EmployeeDto.builder()
                .name(" New Name ")
                .email(" NEW@Store.com ")
                .department(" Engineering ")
                .build());

        assertEquals("New Name", updated.getName());
        assertEquals("new@store.com", updated.getEmail());
        assertEquals("Engineering", updated.getDepartment());

        when(userRepository.existsByEmailIgnoreCaseAndIdNot("dup@store.com", 3L)).thenReturn(true);
        assertThrows(DuplicateResourceException.class, () -> service.update(3L, EmployeeDto.builder()
                .name("Dup")
                .email("dup@store.com")
                .department("Sales")
                .build()));
    }

    @Test
    void deleteByIdThrowsWhenMissingAndDeletesWhenUnassigned() {
        when(employeeRepository.existsById(99L)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> service.deleteById(99L));

        when(employeeRepository.existsById(3L)).thenReturn(true);
        when(ordersRepository.existsByEmployeeId(3L)).thenReturn(false);

        service.deleteById(3L);

        verify(employeeRepository).deleteById(3L);
    }
}
