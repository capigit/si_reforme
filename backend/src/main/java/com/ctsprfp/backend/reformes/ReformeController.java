package com.ctsprfp.backend.reformes;

import com.ctsprfp.backend.common.PageResponse;
import com.ctsprfp.backend.reformes.dto.ReformeRequest;
import com.ctsprfp.backend.reformes.dto.ReformeResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reformes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ReformeController {

    private final ReformeService reformeService;

    @GetMapping
    public PageResponse<ReformeResponse> list(
            @RequestParam(required = false) Long poleId,
            @RequestParam(required = false) StatutReforme statut,
            @RequestParam(required = false) Long axeId,
            Pageable pageable
    ) {
        return PageResponse.from(reformeService.list(poleId, statut, axeId, pageable));
    }

    @GetMapping("/{id}")
    public ReformeResponse get(@PathVariable Long id) {
        return reformeService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_POLE')")
    public ReformeResponse create(@Valid @RequestBody ReformeRequest request) {
        return reformeService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_POLE')")
    public ReformeResponse update(@PathVariable Long id, @Valid @RequestBody ReformeRequest request) {
        return reformeService.update(id, request);
    }
}
