package com.ctsprfp.backend.users;

import com.ctsprfp.backend.users.dto.PoleRequest;
import com.ctsprfp.backend.users.dto.PoleResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/poles")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class PoleController {

    private final PoleService poleService;

    @GetMapping
    public List<PoleResponse> list() {
        return poleService.list();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PoleResponse create(@Valid @RequestBody PoleRequest request) {
        return poleService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public PoleResponse update(@PathVariable Long id, @Valid @RequestBody PoleRequest request) {
        return poleService.update(id, request);
    }
}
