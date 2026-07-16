package com.ctsprfp.backend.actions;

import com.ctsprfp.backend.actions.dto.ActionRequest;
import com.ctsprfp.backend.actions.dto.ActionResponse;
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
@RequestMapping("/api/reformes/{reformeId}/actions")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class ActionController {

    private final ActionService actionService;

    @GetMapping
    public List<ActionResponse> list(@PathVariable Long reformeId) {
        return actionService.listByReforme(reformeId);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_POLE','ASSISTANT_TECHNIQUE')")
    public ActionResponse create(@PathVariable Long reformeId, @Valid @RequestBody ActionRequest request) {
        return actionService.create(reformeId, request);
    }

    @PutMapping("/{actionId}")
    @PreAuthorize("hasAnyRole('ADMIN','CHEF_POLE','ASSISTANT_TECHNIQUE')")
    public ActionResponse update(
            @PathVariable Long reformeId,
            @PathVariable Long actionId,
            @Valid @RequestBody ActionRequest request
    ) {
        return actionService.update(reformeId, actionId, request);
    }
}
