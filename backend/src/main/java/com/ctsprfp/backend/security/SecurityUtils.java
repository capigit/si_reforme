package com.ctsprfp.backend.security;

import com.ctsprfp.backend.users.Role;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static CustomUserDetails currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        return principal instanceof CustomUserDetails cud ? cud : null;
    }

    public static Long currentUserId() {
        CustomUserDetails user = currentUser();
        return user != null ? user.getId() : null;
    }

    public static Role currentUserRole() {
        CustomUserDetails user = currentUser();
        return user != null ? user.getRole() : null;
    }

    public static Long currentUserPoleId() {
        CustomUserDetails user = currentUser();
        return user != null ? user.getPoleId() : null;
    }

    /** Admin et Secrétaire Exécutif ont une visibilité globale, tous pôles confondus. */
    public static boolean hasGlobalAccess() {
        Role role = currentUserRole();
        return role == Role.ADMIN || role == Role.SECRETAIRE_EXECUTIF;
    }

    public static boolean isLecteur() {
        return currentUserRole() == Role.LECTEUR;
    }
}
