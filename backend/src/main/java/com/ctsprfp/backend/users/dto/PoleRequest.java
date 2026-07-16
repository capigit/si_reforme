package com.ctsprfp.backend.users.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PoleRequest(
        @NotBlank @Size(max = 150) String nom,
        String description
) {
}
