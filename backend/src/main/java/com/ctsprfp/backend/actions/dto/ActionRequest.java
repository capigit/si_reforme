package com.ctsprfp.backend.actions.dto;

import com.ctsprfp.backend.actions.EtatExecution;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record ActionRequest(
        @NotBlank @Size(max = 255) String intitule,
        String description,
        Long responsableId,
        LocalDate echeance,
        @Size(max = 255) String indicateurAssocie,
        @NotNull EtatExecution etatExecution,
        String commentaires
) {
}
