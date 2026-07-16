package com.ctsprfp.backend.users.dto;

import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;
import java.time.Instant;

public record UserResponse(
        Long id,
        String nom,
        String prenom,
        String email,
        Role role,
        Long poleId,
        String poleNom,
        boolean actif,
        Instant derniereConnexion,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getRole(),
                user.getPole() != null ? user.getPole().getId() : null,
                user.getPole() != null ? user.getPole().getNom() : null,
                user.isActif(),
                user.getDerniereConnexion(),
                user.getCreatedAt()
        );
    }
}
