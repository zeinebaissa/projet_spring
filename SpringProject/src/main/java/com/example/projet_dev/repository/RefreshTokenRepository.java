package com.example.projet_dev.repository;

import com.example.projet_dev.entity.RefreshToken;
import com.example.projet_dev.entity.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    Optional<RefreshToken> findByToken(String token);
    Optional<RefreshToken> findByUser(Utilisateur user);
}
