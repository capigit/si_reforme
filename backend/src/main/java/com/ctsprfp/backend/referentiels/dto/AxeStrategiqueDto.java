package com.ctsprfp.backend.referentiels.dto;

import com.ctsprfp.backend.referentiels.AxeStrategique;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AxeStrategiqueDto {

    public record Request(
            @NotBlank @Size(max = 200) String nom,
            String description
    ) {
    }

    public record Response(
            Long id,
            String nom,
            String description
    ) {
        public static Response from(AxeStrategique axe) {
            return new Response(axe.getId(), axe.getNom(), axe.getDescription());
        }
    }
}
