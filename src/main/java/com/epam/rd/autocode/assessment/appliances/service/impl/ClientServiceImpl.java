package com.epam.rd.autocode.assessment.appliances.service.impl;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import com.epam.rd.autocode.assessment.appliances.exception.BusinessRuleException;
import com.epam.rd.autocode.assessment.appliances.exception.DuplicateResourceException;
import com.epam.rd.autocode.assessment.appliances.exception.ResourceNotFoundException;
import com.epam.rd.autocode.assessment.appliances.model.Client;
import com.epam.rd.autocode.assessment.appliances.repository.ClientRepository;
import com.epam.rd.autocode.assessment.appliances.repository.OrdersRepository;
import com.epam.rd.autocode.assessment.appliances.repository.UserRepository;
import com.epam.rd.autocode.assessment.appliances.service.ClientService;
import com.epam.rd.autocode.assessment.appliances.specification.ClientSpecification;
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
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final UserRepository userRepository;
    private final OrdersRepository ordersRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    @Override
    public List<ClientDto> findAll() {
        return clientRepository.findAll(Sort.by(Sort.Direction.ASC, "name")).stream()
                .map(client -> modelMapper.map(client, ClientDto.class))
                .toList();
    }

    @Override
    public Page<ClientDto> findAll(Pageable pageable) {
        return findAll(null, pageable);
    }

    @Override
    public Page<ClientDto> findAll(String keyword, Pageable pageable) {
        Pageable effectivePageable = pageable.getSort().isSorted()
                ? pageable
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.DESC, "id"));
        return clientRepository.findAll(ClientSpecification.hasKeyword(keyword), effectivePageable)
                .map(client -> modelMapper.map(client, ClientDto.class));
    }

    @Override
    public ClientDto findById(Long id) {
        Client client = getClientOrThrow(id);
        return modelMapper.map(client, ClientDto.class);
    }

    @Override
    public ClientDto findByEmail(String email) {
        Client client = clientRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with email: " + email));
        return modelMapper.map(client, ClientDto.class);
    }

    @Override
    @Transactional
    public ClientDto register(ClientRegistrationDto dto) {
        if (!Objects.equals(dto.getPassword(), dto.getConfirmPassword())) {
            throw new BusinessRuleException("Password and confirmation password do not match");
        }

        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        String normalizedCard = dto.getCard().trim();

        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateResourceException("User with email '" + normalizedEmail + "' already exists");
        }
        if (clientRepository.existsByCard(normalizedCard)) {
            throw new DuplicateResourceException("Client with card '" + normalizedCard + "' already exists");
        }

        Client client = Client.builder()
                .name(dto.getName().trim())
                .email(normalizedEmail)
                .password(passwordEncoder.encode(dto.getPassword()))
                .card(normalizedCard)
                .build();

        Client saved = clientRepository.save(client);
        log.info("Registered client id={} email='{}'", saved.getId(), saved.getEmail());
        return modelMapper.map(saved, ClientDto.class);
    }

    @Override
    @Transactional
    public ClientDto update(Long id, ClientDto dto) {
        Client existing = getClientOrThrow(id);
        String normalizedEmail = dto.getEmail().trim().toLowerCase();
        String normalizedCard = dto.getCard().trim();

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(normalizedEmail, id)) {
            throw new DuplicateResourceException("User with email '" + normalizedEmail + "' already exists");
        }
        if (clientRepository.existsByCardAndIdNot(normalizedCard, id)) {
            throw new DuplicateResourceException("Client with card '" + normalizedCard + "' already exists");
        }

        existing.setName(dto.getName().trim());
        existing.setEmail(normalizedEmail);
        existing.setCard(normalizedCard);

        Client saved = clientRepository.save(existing);
        log.info("Updated client id={} email='{}'", saved.getId(), saved.getEmail());
        return modelMapper.map(saved, ClientDto.class);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Client not found with id: " + id);
        }
        if (ordersRepository.existsByClientId(id)) {
            throw new BusinessRuleException("Cannot delete client id=" + id + " because they have existing orders");
        }
        clientRepository.deleteById(id);
        log.info("Deleted client id={}", id);
    }

    private Client getClientOrThrow(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
    }
}
