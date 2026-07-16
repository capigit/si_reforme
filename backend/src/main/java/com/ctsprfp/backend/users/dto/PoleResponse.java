package com.ctsprfp.backend.users.dto;

import com.ctsprfp.backend.users.Pole;

public record PoleResponse(
        Long id,
        String nom,
        String description
) {
    public static PoleResponse from(Pole pole) {
        return new PoleResponse(pole.getId(), pole.getNom(), pole.getDescription());
    }
}
