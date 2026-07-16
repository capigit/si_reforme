package com.ctsprfp.backend.reformes.dto;

import com.ctsprfp.backend.reformes.StatutReforme;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ReformeRequest(
        @NotBlank @Size(max = 255) String intitule,
        String description,
        Long axeStrategiqueId,
        @NotNull Long poleId,
        Long structurePorteuseId,
        Long responsableId,
        LocalDate dateDebut,
        LocalDate dateFinPrevue,
        LocalDate dateFinReelle,
        @NotNull StatutReforme statut,
        @NotNull @Min(0) @Max(100) Integer niveauAvancement
) {
}
