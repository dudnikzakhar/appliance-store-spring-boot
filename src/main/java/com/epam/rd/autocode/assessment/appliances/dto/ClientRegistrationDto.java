package com.epam.rd.autocode.assessment.appliances.dto;

import com.epam.rd.autocode.assessment.appliances.validation.PasswordsMatch;
import com.epam.rd.autocode.assessment.appliances.validation.StrongPassword;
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
@PasswordsMatch(message = "{validation.clientRegistration.confirmPassword.mismatch}")
public class ClientRegistrationDto {

    @NotBlank(message = "{validation.clientRegistration.name.notBlank}")
    @Size(min = 2, max = 100, message = "{validation.clientRegistration.name.size}")
    private String name;

    @NotBlank(message = "{validation.clientRegistration.email.notBlank}")
    @Email(message = "{validation.clientRegistration.email.format}")
    @Size(max = 150, message = "{validation.clientRegistration.email.size}")
    private String email;

    @NotBlank(message = "{validation.clientRegistration.password.notBlank}")
    @Size(min = 8, max = 128, message = "{validation.clientRegistration.password.size}")
    @StrongPassword
    private String password;

    @NotBlank(message = "{validation.clientRegistration.confirmPassword.notBlank}")
    private String confirmPassword;

    @NotBlank(message = "{validation.clientRegistration.card.notBlank}")
    @Size(min = 4, max = 32, message = "{validation.clientRegistration.card.size}")
    private String card;
}
