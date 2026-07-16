package com.ctsprfp.backend.security.dto;

import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;

public record UserSummary(
        Long id,
        String nom,
        String prenom,
        String email,
        Role role,
        Long poleId,
        String poleNom
) {
    public static UserSummary from(User user) {
        return new UserSummary(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getRole(),
                user.getPole() != null ? user.getPole().getId() : null,
                user.getPole() != null ? user.getPole().getNom() : null
        );
    }
}
