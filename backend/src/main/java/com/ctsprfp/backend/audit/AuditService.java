package com.ctsprfp.backend.audit;

import com.ctsprfp.backend.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(String action, String entite, Long entiteId, String details) {
        logForUser(SecurityUtils.currentUserId(), action, entite, entiteId, details);
    }

    /**
     * À utiliser quand l'acteur n'est pas encore présent dans le SecurityContext (ex. login),
     * puisque le filtre JWT ne peuple le contexte que pour les requêtes authentifiées.
     */
    public void logForUser(Long userId, String action, String entite, Long entiteId, String details) {
        AuditLog entry = AuditLog.builder()
                .utilisateurId(userId)
                .action(action)
                .entite(entite)
                .entiteId(entiteId)
                .details(details)
                .adresseIp(currentIp())
                .build();
        auditLogRepository.save(entry);
    }

    private String currentIp() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return null;
        }
        HttpServletRequest request = attrs.getRequest();
        String forwarded = request.getHeader("X-Forwarded-For");
        return forwarded != null ? forwarded.split(",")[0].trim() : request.getRemoteAddr();
    }
}
