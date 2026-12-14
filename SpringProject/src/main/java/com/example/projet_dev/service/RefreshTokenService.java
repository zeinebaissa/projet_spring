package com.example.projet_dev.service;

import com.example.projet_dev.entity.RefreshToken;
import com.example.projet_dev.repository.RefreshTokenRepository;
import com.example.projet_dev.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Value("${ahlem.app.jwtRefreshExpirationMs}")
    private Long refreshTokenDurationMs;

    public RefreshToken createRefreshToken(Long userId) {
        var user = utilisateurRepository.findById(userId).orElseThrow();
        // un seul token par utilisateur : on réutilise la ligne existante
        RefreshToken token = refreshTokenRepository.findByUser(user).orElseGet(RefreshToken::new);
        token.setUser(user);
        token.setExpiryDate(Instant.now().plusMillis(refreshTokenDurationMs));
        token.setToken(UUID.randomUUID().toString());
        return refreshTokenRepository.save(token);
    }

    public RefreshToken verifier(String value) {
        RefreshToken token = refreshTokenRepository.findByToken(value)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Refresh token inconnu"));
        if (token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Refresh token expiré");
        }
        return token;
    }
}
