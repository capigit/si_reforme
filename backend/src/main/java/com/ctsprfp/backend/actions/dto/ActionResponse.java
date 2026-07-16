package com.ctsprfp.backend.actions.dto;

import com.ctsprfp.backend.actions.Action;
import com.ctsprfp.backend.actions.EtatExecution;
import java.time.Instant;
import java.time.LocalDate;

public record ActionResponse(
        Long id,
        Long reformeId,
        String intitule,
        String description,
        Long responsableId,
        String responsableNom,
        LocalDate echeance,
        String indicateurAssocie,
        EtatExecution etatExecution,
        String commentaires,
        Instant createdAt,
        Instant updatedAt
) {
    public static ActionResponse from(Action a) {
        return new ActionResponse(
                a.getId(),
                a.getReforme().getId(),
                a.getIntitule(),
                a.getDescription(),
                a.getResponsable() != null ? a.getResponsable().getId() : null,
                a.getResponsable() != null ? a.getResponsable().getNomComplet() : null,
                a.getEcheance(),
                a.getIndicateurAssocie(),
                a.getEtatExecution(),
                a.getCommentaires(),
                a.getCreatedAt(),
                a.getUpdatedAt()
        );
    }
}
