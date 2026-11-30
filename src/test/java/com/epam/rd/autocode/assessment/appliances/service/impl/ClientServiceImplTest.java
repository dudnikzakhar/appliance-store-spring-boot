package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.config.MapperConfig;
import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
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
class ClientServiceImplTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private OrdersRepository ordersRepository;

    private PasswordEncoder passwordEncoder;
    private ClientServiceImpl service;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        service = new ClientServiceImpl(
                clientRepository,
                userRepository,
                ordersRepository,
                passwordEncoder,
                new MapperConfig().modelMapper()
        );
    }

    @Test
    void registerEncodesPasswordWithBCryptAndSavesClient() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .name("Alice")
                .email("Alice@Example.com")
                .password("StrongPass1!")
                .confirmPassword("StrongPass1!")
                .card("5326-9090")
                .build();

        when(userRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(clientRepository.existsByCard("5326-9090")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> {
            Client c = inv.getArgument(0);
            c.setId(42L);
            return c;
        });

        ClientDto saved = service.register(dto);

        ArgumentCaptor<Client> captor = ArgumentCaptor.forClass(Client.class);
        verify(clientRepository).save(captor.capture());
        assertNotEquals("StrongPass1!", captor.getValue().getPassword());
        assertTrue(passwordEncoder.matches("StrongPass1!", captor.getValue().getPassword()));
        assertEquals(42L, saved.getId());
        assertEquals("alice@example.com", saved.getEmail());
    }

    @Test
    void registerThrowsOnPasswordMismatch() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .name("Alice")
                .email("alice@example.com")
                .password("StrongPass1!")
                .confirmPassword("Different1!")
                .card("5326-9090")
                .build();

        assertThrows(BusinessRuleException.class, () -> service.register(dto));
    }

    @Test
    void registerThrowsOnDuplicateEmail() {
        ClientRegistrationDto dto = ClientRegistrationDto.builder()
                .name("Alice")
                .email("alice@example.com")
                .password("StrongPass1!")
                .confirmPassword("StrongPass1!")
                .card("5326-9090")
                .build();

        when(userRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> service.register(dto));
    }

    @Test
    void updateUpdatesFieldsAndChecksUniqueness() {
        Client existing = new Client(1L, "Old", "old@mail.com", "hashed", "1111-1111");
        when(clientRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmailIgnoreCaseAndIdNot("new@mail.com", 1L)).thenReturn(false);
        when(clientRepository.existsByCardAndIdNot("2222-2222", 1L)).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenAnswer(inv -> inv.getArgument(0));

        ClientDto updated = service.update(1L, ClientDto.builder()
                .name("New Name").email("new@mail.com").card("2222-2222").build());

        assertEquals("New Name", updated.getName());
        assertEquals("new@mail.com", updated.getEmail());
        assertEquals("2222-2222", updated.getCard());
    }

    @Test
    void deleteByIdBlocksWhenClientHasOrders() {
        when(clientRepository.existsById(1L)).thenReturn(true);
        when(ordersRepository.existsByClientId(1L)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> service.deleteById(1L));
    }

    @Test
    @SuppressWarnings("unchecked")
    void findAllWithKeywordUsesSpecificationAndDefaultsToIdDesc() {
        Client client = new Client(5L, "Mercury", "mercury@gmail.com", "hashed", "5326-1111");
        when(clientRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(client)));

        Page<ClientDto> result = service.findAll("mercury", PageRequest.of(0, 10));

        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(clientRepository).findAll(any(Specification.class), pageableCaptor.capture());
        assertEquals(Sort.Direction.DESC, pageableCaptor.getValue().getSort().getOrderFor("id").getDirection());
        assertEquals(1, result.getTotalElements());
        assertEquals("Mercury", result.getContent().get(0).getName());
    }
}
