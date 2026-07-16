package com.ctsprfp.backend.audit;

import java.time.Instant;

public record AuditLogResponse(
        Long id,
        Long utilisateurId,
        String action,
        String entite,
        Long entiteId,
        Instant dateAction,
        String details,
        String adresseIp
) {
    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(
                log.getId(),
                log.getUtilisateurId(),
                log.getAction(),
                log.getEntite(),
                log.getEntiteId(),
                log.getDateAction(),
                log.getDetails(),
                log.getAdresseIp()
        );
    }
}
