package com.darijadiali.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank(message = "Le prénom ou pseudo est obligatoire.")
            @Size(max = 60, message = "Le pseudo ne doit pas dépasser 60 caractères.")
            String displayName,
            @NotBlank(message = "L'email est obligatoire.")
            @Email(message = "L'email n'est pas valide.")
            String email,
            @NotBlank(message = "Le mot de passe est obligatoire.")
            @Size(min = 8, max = 100, message = "Le mot de passe doit contenir au moins 8 caractères.")
            String password) {
    }

    public record LoginRequest(
            @NotBlank(message = "L'email est obligatoire.") String email,
            @NotBlank(message = "Le mot de passe est obligatoire.") String password) {
    }

    public record UserDto(Long id, String displayName, String email, String role) {
    }

    public record AuthResponse(String token, UserDto user) {
    }
}
