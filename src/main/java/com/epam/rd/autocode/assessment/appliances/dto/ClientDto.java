package com.epam.rd.autocode.assessment.appliances.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientDto {
    private Long id;

    @NotBlank(message = "{validation.client.name.notBlank}")
    @Size(min = 2, max = 100, message = "{validation.client.name.size}")
    private String name;

    @NotBlank(message = "{validation.client.email.notBlank}")
    @Email(message = "{validation.client.email.format}")
    @Size(max = 150, message = "{validation.client.email.size}")
    private String email;

    @NotBlank(message = "{validation.client.card.notBlank}")
    @Size(min = 4, max = 32, message = "{validation.client.card.size}")
    private String card;
}