package org.fl.authservice.dto;

import jakarta.validation.constraints.*;

public record CreateUserDto (
        @NotBlank
        String firstName,
        @NotBlank
        String LastName,
        @NotBlank
        @Email
        String email,
        @NotNull
        @Size(min = 6, max = 16)
        String password
) {}
