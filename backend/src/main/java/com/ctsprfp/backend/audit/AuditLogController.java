package com.ctsprfp.backend.audit;

import com.ctsprfp.backend.common.PageResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('ADMIN','SECRETAIRE_EXECUTIF')")
public class AuditLogController {

    private final AuditLogRepository auditLogRepository;

    @GetMapping
    public PageResponse<AuditLogResponse> list(Pageable pageable) {
        return PageResponse.from(auditLogRepository.findAllByOrderByDateActionDesc(pageable).map(AuditLogResponse::from));
    }
}
