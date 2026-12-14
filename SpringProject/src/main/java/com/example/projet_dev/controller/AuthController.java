package com.example.projet_dev.controller;

import com.example.projet_dev.dto.JwtResponse;
import com.example.projet_dev.dto.LoginRequest;
import com.example.projet_dev.dto.SignupRequest;
import com.example.projet_dev.entity.*;
import com.example.projet_dev.repository.UtilisateurRepository;
import com.example.projet_dev.security.JwtUtils;
import com.example.projet_dev.security.UserDetailsImpl;
import com.example.projet_dev.service.RefreshTokenService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UtilisateurRepository repository;
    private final PasswordEncoder encoder;
    private final JwtUtils jwtUtils;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, String> signup(@Valid @RequestBody SignupRequest request) {
        if (repository.existsByEmail(request.email())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email deja utilise");
        }

        String role = request.role() == null ? "donneur" : request.role().toLowerCase();

        Utilisateur user = switch (role) {
            case "admin" -> new Admin();
            case "donneur" -> {
                Donneur donneur = new Donneur();
                donneur.setDisponibilite(true);
                donneur.setTotalDons(0);
                // Champs optionnels fournis par le donneur lui-meme
                if (request.dateNaissance() != null) donneur.setDateNaissance(request.dateNaissance());
                if (request.sexe() != null)          donneur.setSexe(request.sexe());
                if (request.groupeSanguin() != null)  donneur.setGroupeSanguin(request.groupeSanguin());
                if (request.telephone() != null)      donneur.setTelephone(request.telephone());
                if (request.ville() != null)          donneur.setVille(request.ville());
                if (request.poids() != null)          donneur.setPoids(request.poids());
                if (request.hemoglobine() != null)    donneur.setHemoglobine(request.hemoglobine());
                yield donneur;
            }
            case "hopital" -> new Hopital();
            case "centre"  -> new CentreDeDon();
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role invalide");
        };

        user.setNom(request.nom());
        user.setEmail(request.email());
        user.setMotDePasse(encoder.encode(request.motDePasse()));
        repository.save(user);

        return Map.of("message", "Inscription reussie");
    }

    @PostMapping("/signin")
    public JwtResponse signin(@Valid @RequestBody LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));

        UserDetailsImpl user = (UserDetailsImpl) authentication.getPrincipal();

        return new JwtResponse(
                jwtUtils.generateJwtToken(user),
                refreshTokenService.createRefreshToken(user.getId()).getToken(),
                user.getId(),
                user.getNom(),
                user.getEmail(),
                user.getAuthorities().iterator().next().getAuthority());
    }

    @PostMapping("/refreshtoken")
    public Map<String, String> refresh(@RequestBody Map<String, String> body) {
        RefreshToken token = refreshTokenService.verifier(body.get("refreshToken"));
        return Map.of("token", jwtUtils.generateTokenFromUsername(token.getUser().getEmail()));
    }
}
