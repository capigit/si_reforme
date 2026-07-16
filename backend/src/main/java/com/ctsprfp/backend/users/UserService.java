package com.ctsprfp.backend.users;

import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.BadRequestException;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.users.dto.ChangePasswordRequest;
import com.ctsprfp.backend.users.dto.UserCreateRequest;
import com.ctsprfp.backend.users.dto.UserResponse;
import com.ctsprfp.backend.users.dto.UserUpdateRequest;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;
    private final PoleRepository poleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public Page<UserResponse> list(Pageable pageable) {
        return userRepository.findAll(pageable).map(UserResponse::from);
    }

    public List<UserResponse> directory() {
        return userRepository.findByActifTrueOrderByNomAscPrenomAsc().stream().map(UserResponse::from).toList();
    }

    public UserResponse get(Long id) {
        return UserResponse.from(findEntity(id));
    }

    User findEntity(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Utilisateur", id));
    }

    @Transactional
    public UserResponse create(UserCreateRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("Un utilisateur avec cet email existe déjà");
        }
        Pole pole = resolvePole(request.poleId());
        User user = User.builder()
                .nom(request.nom())
                .prenom(request.prenom())
                .email(request.email())
                .motDePasseHash(passwordEncoder.encode(request.motDePasse()))
                .role(request.role())
                .pole(pole)
                .actif(true)
                .build();
        user = userRepository.save(user);
        auditService.log("CREATE_USER", "User", user.getId(), "Création de l'utilisateur " + user.getEmail());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = findEntity(id);
        if (!user.getEmail().equalsIgnoreCase(request.email())
                && userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new BadRequestException("Un utilisateur avec cet email existe déjà");
        }
        user.setNom(request.nom());
        user.setPrenom(request.prenom());
        user.setEmail(request.email());
        user.setRole(request.role());
        user.setPole(resolvePole(request.poleId()));
        auditService.log("UPDATE_USER", "User", user.getId(), "Mise à jour de l'utilisateur " + user.getEmail());
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse changePassword(Long id, ChangePasswordRequest request) {
        User user = findEntity(id);
        user.setMotDePasseHash(passwordEncoder.encode(request.motDePasse()));
        auditService.log("CHANGE_PASSWORD", "User", user.getId(), "Changement de mot de passe");
        return UserResponse.from(user);
    }

    @Transactional
    public UserResponse setActive(Long id, boolean actif) {
        User user = findEntity(id);
        user.setActif(actif);
        auditService.log(actif ? "ACTIVATE_USER" : "DEACTIVATE_USER", "User", user.getId(), null);
        return UserResponse.from(user);
    }

    private Pole resolvePole(Long poleId) {
        if (poleId == null) {
            return null;
        }
        return poleRepository.findById(poleId)
                .orElseThrow(() -> ResourceNotFoundException.of("Pôle", poleId));
    }
}
