package com.example.projet_dev.dto;

public record JwtResponse(String token, String refreshToken, Long id,
                          String nom, String email, String role) {
}
