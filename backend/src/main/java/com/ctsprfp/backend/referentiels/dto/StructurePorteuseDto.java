package com.ctsprfp.backend.referentiels.dto;

import com.ctsprfp.backend.referentiels.StructurePorteuse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StructurePorteuseDto {

    public record Request(
            @NotBlank @Size(max = 200) String nom,
            @Size(max = 50) String sigle
    ) {
    }

    public record Response(
            Long id,
            String nom,
            String sigle
    ) {
        public static Response from(StructurePorteuse structure) {
            return new Response(structure.getId(), structure.getNom(), structure.getSigle());
        }
    }
}
