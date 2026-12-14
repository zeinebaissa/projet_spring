package com.example.projet_dev.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record SignupRequest(
        @NotBlank String nom,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 6, max = 40) String motDePasse,
        String role,
        // Champs optionnels pour les donneurs
        LocalDate dateNaissance,
        String sexe,
        String groupeSanguin,
        String telephone,
        String ville,
        Float poids,
        Float hemoglobine) {
}
