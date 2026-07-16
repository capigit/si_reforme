package com.ctsprfp.backend.reformes.dto;

import com.ctsprfp.backend.reformes.Reforme;
import com.ctsprfp.backend.reformes.StatutReforme;
import java.time.Instant;
import java.time.LocalDate;

public record ReformeResponse(
        Long id,
        String intitule,
        String description,
        Long axeStrategiqueId,
        String axeStrategiqueNom,
        Long poleId,
        String poleNom,
        Long structurePorteuseId,
        String structurePorteuseNom,
        Long responsableId,
        String responsableNom,
        LocalDate dateDebut,
        LocalDate dateFinPrevue,
        LocalDate dateFinReelle,
        StatutReforme statut,
        Integer niveauAvancement,
        Instant createdAt,
        Instant updatedAt
) {
    public static ReformeResponse from(Reforme r) {
        return new ReformeResponse(
                r.getId(),
                r.getIntitule(),
                r.getDescription(),
                r.getAxeStrategique() != null ? r.getAxeStrategique().getId() : null,
                r.getAxeStrategique() != null ? r.getAxeStrategique().getNom() : null,
                r.getPole().getId(),
                r.getPole().getNom(),
                r.getStructurePorteuse() != null ? r.getStructurePorteuse().getId() : null,
                r.getStructurePorteuse() != null ? r.getStructurePorteuse().getNom() : null,
                r.getResponsable() != null ? r.getResponsable().getId() : null,
                r.getResponsable() != null ? r.getResponsable().getNomComplet() : null,
                r.getDateDebut(),
                r.getDateFinPrevue(),
                r.getDateFinReelle(),
                r.getStatut(),
                r.getNiveauAvancement(),
                r.getCreatedAt(),
                r.getUpdatedAt()
        );
    }
}
