package com.ctsprfp.backend.users;

import com.ctsprfp.backend.common.PageResponse;
import com.ctsprfp.backend.users.dto.ChangePasswordRequest;
import com.ctsprfp.backend.users.dto.UserCreateRequest;
import com.ctsprfp.backend.users.dto.UserResponse;
import com.ctsprfp.backend.users.dto.UserUpdateRequest;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    private final UserService userService;

    /** Annuaire minimal des utilisateurs actifs, utilisé pour peupler les listes "responsable" dans les autres modules. */
    @GetMapping("/directory")
    @PreAuthorize("isAuthenticated()")
    public List<UserResponse> directory() {
        return userService.directory();
    }

    @GetMapping
    public PageResponse<UserResponse> list(Pageable pageable) {
        return PageResponse.from(userService.list(pageable));
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) {
        return userService.get(id);
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.ok(userService.create(request));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserUpdateRequest request) {
        return userService.update(id, request);
    }

    @PatchMapping("/{id}/password")
    public UserResponse changePassword(@PathVariable Long id, @Valid @RequestBody ChangePasswordRequest request) {
        return userService.changePassword(id, request);
    }

    @PatchMapping("/{id}/activer")
    public UserResponse activate(@PathVariable Long id) {
        return userService.setActive(id, true);
    }

    @PatchMapping("/{id}/desactiver")
    public UserResponse deactivate(@PathVariable Long id) {
        return userService.setActive(id, false);
    }
}
