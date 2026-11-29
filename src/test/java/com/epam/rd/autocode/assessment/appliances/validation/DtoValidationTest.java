package com.epam.rd.autocode.assessment.appliances.validation;

import com.epam.rd.autocode.assessment.appliances.dto.*;
import com.epam.rd.autocode.assessment.appliances.model.Category;
import com.epam.rd.autocode.assessment.appliances.model.PowerType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class DtoValidationTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void closeFactory() {
        factory.close();
    }

    @Test
    void validClientRegistrationDtoPasses() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .name("Alice Smith")
                .email("alice@example.com")
                .password("StrongPass1!")
                .confirmPassword("StrongPass1!")
                .card("5326-1234")
                .build();

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void invalidClientRegistrationDtoReportsAllConstraintViolations() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .name("A")
                .email("not-an-email")
                .password("weak")
                .confirmPassword("other")
                .card("12")
                .build();

        Set<String> fields = violatedFields(dto);
        assertTrue(fields.containsAll(Set.of("name", "email", "password", "confirmPassword", "card")));
    }

    @Test
    void clientRegistrationDtoDetectsBlankFields() {
        ClientRegistrationDto dto = new ClientRegistrationDto();
        Set<String> fields = violatedFields(dto);
        assertEquals(Set.of("name", "email", "password", "confirmPassword", "card"), fields);
    }

    @Test
    void validEmployeeCreateDtoPasses() {
        EmployeeCreateDto dto = EmployeeCreateDto.builder()
                .name("Bob Jones")
                .email("bob@store.com")
                .password("SecurePass9@")
                .confirmPassword("SecurePass9@")
                .department("Sales")
                .build();

        assertTrue(validator.validate(dto).isEmpty());
    }

    @Test
    void invalidEmployeeCreateDtoReportsViolations() {
        EmployeeCreateDto dto = EmployeeCreateDto.builder()
                .name("")
                .email("bad")
                .password("noupper1!")
                .confirmPassword("mismatch1!")
                .department("X")
                .build();

        Set<String> fields = violatedFields(dto);
        assertTrue(fields.containsAll(Set.of("name", "email", "password", "confirmPassword", "department")));
    }

    @Test
    void clientDtoAndEmployeeDtoValidateFields() {
        ClientDto validClient = ClientDto.builder()
                .id(1L).name("John").email("john@mail.com").card("5326-1111").build();
        assertTrue(validator.validate(validClient).isEmpty());

        ClientDto invalidClient = ClientDto.builder()
                .name("J").email("bad").card("1").build();
        assertEquals(Set.of("name", "email", "card"), violatedFields(invalidClient));

        EmployeeDto validEmp = EmployeeDto.builder()
                .id(1L).name("Jane").email("jane@mail.com").department("Support").build();
        assertTrue(validator.validate(validEmp).isEmpty());

        EmployeeDto invalidEmp = EmployeeDto.builder()
                .name("").email("invalid").department("").build();
        assertEquals(Set.of("name", "email", "department"), violatedFields(invalidEmp));
    }

    @Test
    void manufacturerDtoValidatesName() {
        assertTrue(validator.validate(ManufacturerDto.builder().name("Samsung").build()).isEmpty());
        assertEquals(Set.of("name"), violatedFields(ManufacturerDto.builder().name("").build()));
        assertEquals(Set.of("name"), violatedFields(ManufacturerDto.builder().name("A").build()));
        assertEquals(Set.of("name"), violatedFields(ManufacturerDto.builder().name("A".repeat(101)).build()));
    }

    @Test
    void applianceDtoAndApplianceFormDtoValidateAllFields() {
        ApplianceFormDto validForm = ApplianceFormDto.builder()
                .name("Washer")
                .category(Category.BIG)
                .model("W-500")
                .manufacturerId(1L)
                .powerType(PowerType.AC220)
                .characteristic("Quiet motor")
                .description("Energy efficient")
                .power(1200)
                .price(new BigDecimal("299.99"))
                .build();
        assertTrue(validator.validate(validForm).isEmpty());

        ApplianceFormDto invalidForm = ApplianceFormDto.builder()
                .name("")
                .category(null)
                .model("M".repeat(101))
                .manufacturerId(null)
                .powerType(null)
                .characteristic("")
                .description("D".repeat(4001))
                .power(0)
                .price(new BigDecimal("0.00"))
                .build();
        assertEquals(
                Set.of("name", "category", "model", "manufacturerId", "powerType", "characteristic", "description", "power", "price"),
                violatedFields(invalidForm)
        );

        ApplianceDto validDto = ApplianceDto.builder()
                .id(1L)
                .name("Mixer")
                .category(Category.SMALL)
                .model("MX-1")
                .manufacturerId(2L)
                .manufacturerName("Bosch")
                .powerType(PowerType.AC110)
                .characteristic("Compact")
                .power(300)
                .price(new BigDecimal("49.50"))
                .build();
        assertTrue(validator.validate(validDto).isEmpty());
    }

    @Test
    void applianceFilterDtoValidatesRanges() {
        assertTrue(validator.validate(new ApplianceFilterDto()).isEmpty());

        ApplianceFilterDto invalid = ApplianceFilterDto.builder()
                .minPrice(new BigDecimal("-1.00"))
                .maxPrice(new BigDecimal("-5.00"))
                .page(-1)
                .size(200)
                .build();
        assertEquals(Set.of("minPrice", "maxPrice", "page", "size"), violatedFields(invalid));

        ApplianceFilterDto zeroSize = ApplianceFilterDto.builder().size(0).build();
        assertEquals(Set.of("size"), violatedFields(zeroSize));
    }

    @Test
    void orderDtoAndNestedOrderRowDtoValidateFields() {
        OrderDto valid = OrderDto.builder()
                .clientId(1L)
                .orderRows(List.of(OrderRowDto.builder().applianceId(2L).number(3L).build()))
                .build();
        assertTrue(validator.validate(valid).isEmpty());

        OrderDto invalid = OrderDto.builder()
                .clientId(null)
                .orderRows(List.of(OrderRowDto.builder().applianceId(null).number(0L).build()))
                .build();
        Set<String> fields = violatedFields(invalid);
        assertTrue(fields.contains("clientId"));
        assertTrue(fields.contains("orderRows[0].applianceId"));
        assertTrue(fields.contains("orderRows[0].number"));
    }

    private Set<String> violatedFields(Object dto) {
        return validator.validate(dto).stream()
                .map(v -> v.getPropertyPath().toString())
                .collect(Collectors.toSet());
    }
}
