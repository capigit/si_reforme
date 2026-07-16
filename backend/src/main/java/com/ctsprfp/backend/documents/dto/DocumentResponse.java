package com.ctsprfp.backend.documents.dto;

import com.ctsprfp.backend.documents.Document;
import java.time.Instant;

public record DocumentResponse(
        Long id,
        String nomFichier,
        String typeMime,
        Long taille,
        Long reformeId,
        Long actionId,
        String uploadeParNom,
        Instant dateUpload
) {
    public static DocumentResponse from(Document d) {
        return new DocumentResponse(
                d.getId(),
                d.getNomFichier(),
                d.getTypeMime(),
                d.getTaille(),
                d.getReforme() != null ? d.getReforme().getId() : null,
                d.getAction() != null ? d.getAction().getId() : null,
                d.getUploadePar() != null ? d.getUploadePar().getNomComplet() : null,
                d.getDateUpload()
        );
    }
}
