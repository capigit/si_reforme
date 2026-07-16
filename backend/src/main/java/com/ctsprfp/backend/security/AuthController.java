package com.ctsprfp.backend.security;

import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.BadRequestException;
import com.ctsprfp.backend.security.dto.AuthResponse;
import com.ctsprfp.backend.security.dto.LoginRequest;
import com.ctsprfp.backend.security.dto.RefreshRequest;
import com.ctsprfp.backend.security.dto.UserSummary;
import com.ctsprfp.backend.users.User;
import com.ctsprfp.backend.users.UserRepository;
import io.jsonwebtoken.JwtException;
import jakarta.validation.Valid;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final AuditService auditService;

    @PostMapping("/login")
    @Transactional
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.motDePasse()));

        User user = userRepository.findByEmailIgnoreCase(request.email())
                .orElseThrow(() -> new BadCredentialsException("Identifiants invalides"));
        user.setDerniereConnexion(Instant.now());

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String refreshToken = jwtService.generateRefreshToken(userDetails);

        auditService.logForUser(user.getId(), "LOGIN", "User", user.getId(), null);

        return new AuthResponse(accessToken, refreshToken, UserSummary.from(user));
    }

    @PostMapping("/refresh")
    public AuthResponse refresh(@Valid @RequestBody RefreshRequest request) {
        try {
            if (!jwtService.isValid(request.refreshToken()) || !jwtService.isRefreshToken(request.refreshToken())) {
                throw new BadRequestException("Refresh token invalide");
            }
        } catch (JwtException ex) {
            throw new BadRequestException("Refresh token invalide");
        }

        String email = jwtService.extractEmail(request.refreshToken());
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));
        if (!user.isActif()) {
            throw new BadRequestException("Compte désactivé");
        }

        CustomUserDetails userDetails = new CustomUserDetails(user);
        String accessToken = jwtService.generateAccessToken(userDetails);
        String newRefreshToken = jwtService.generateRefreshToken(userDetails);
        return new AuthResponse(accessToken, newRefreshToken, UserSummary.from(user));
    }

    @GetMapping("/me")
    public UserSummary me() {
        Long userId = SecurityUtils.currentUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BadRequestException("Utilisateur introuvable"));
        return UserSummary.from(user);
    }
}
