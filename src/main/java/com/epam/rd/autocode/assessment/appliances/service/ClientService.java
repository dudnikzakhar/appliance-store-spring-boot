package com.epam.rd.autocode.assessment.appliances.service;

import com.epam.rd.autocode.assessment.appliances.dto.ClientDto;
import com.epam.rd.autocode.assessment.appliances.dto.ClientRegistrationDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClientService {

    List<ClientDto> findAll();

    Page<ClientDto> findAll(Pageable pageable);

    Page<ClientDto> findAll(String keyword, Pageable pageable);

    ClientDto findById(Long id);

    ClientDto findByEmail(String email);

    ClientDto register(ClientRegistrationDto dto);

    ClientDto update(Long id, ClientDto dto);

    void deleteById(Long id);
}
