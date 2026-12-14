package com.example.projet_dev.controller;

import com.example.projet_dev.entity.Notification;
import com.example.projet_dev.entity.Utilisateur;
import com.example.projet_dev.repository.NotificationRepository;
import com.example.projet_dev.repository.UtilisateurRepository;
import com.example.projet_dev.security.UserDetailsImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/** Fiche et notifications de l'utilisateur connecte (identifie par le JWT). */
@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final UtilisateurRepository utilisateurRepository;
    private final NotificationRepository notificationRepository;

    @GetMapping
    public Utilisateur me(@AuthenticationPrincipal UserDetailsImpl principal) {
        return utilisateurRepository.findById(principal.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
    }

    @GetMapping("/notifications")
    public List<Notification> notifications(@AuthenticationPrincipal UserDetailsImpl principal) {
        return notificationRepository.findByUtilisateurId(principal.getId());
    }
}
