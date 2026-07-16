package com.ctsprfp.backend.actions;

import com.ctsprfp.backend.actions.dto.ActionRequest;
import com.ctsprfp.backend.actions.dto.ActionResponse;
import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.reformes.Reforme;
import com.ctsprfp.backend.reformes.ReformeRepository;
import com.ctsprfp.backend.security.SecurityUtils;
import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;
import com.ctsprfp.backend.users.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ActionService {

    private final ActionRepository actionRepository;
    private final ReformeRepository reformeRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public List<ActionResponse> listByReforme(Long reformeId) {
        Reforme reforme = findReforme(reformeId);
        checkReadAccess(reforme);
        return actionRepository.findByReformeIdOrderByEcheanceAsc(reformeId).stream()
                .map(ActionResponse::from)
                .toList();
    }

    @Transactional
    public ActionResponse create(Long reformeId, ActionRequest request) {
        Reforme reforme = findReforme(reformeId);
        checkWriteAccess(reforme);
        Action action = Action.builder()
                .reforme(reforme)
                .intitule(request.intitule())
                .description(request.description())
                .responsable(resolveUser(request.responsableId()))
                .echeance(request.echeance())
                .indicateurAssocie(request.indicateurAssocie())
                .etatExecution(request.etatExecution())
                .commentaires(request.commentaires())
                .build();
        action = actionRepository.save(action);
        auditService.log("CREATE_ACTION", "Action", action.getId(), action.getIntitule());
        return ActionResponse.from(action);
    }

    @Transactional
    public ActionResponse update(Long reformeId, Long actionId, ActionRequest request) {
        Action action = actionRepository.findById(actionId)
                .filter(a -> a.getReforme().getId().equals(reformeId))
                .orElseThrow(() -> ResourceNotFoundException.of("Action", actionId));
        checkWriteAccess(action.getReforme());

        action.setIntitule(request.intitule());
        action.setDescription(request.description());
        action.setResponsable(resolveUser(request.responsableId()));
        action.setEcheance(request.echeance());
        action.setIndicateurAssocie(request.indicateurAssocie());
        action.setEtatExecution(request.etatExecution());
        action.setCommentaires(request.commentaires());

        auditService.log("UPDATE_ACTION", "Action", action.getId(), action.getIntitule());
        return ActionResponse.from(action);
    }

    private Reforme findReforme(Long id) {
        return reformeRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Réforme", id));
    }

    private void checkReadAccess(Reforme reforme) {
        if (SecurityUtils.hasGlobalAccess() || SecurityUtils.isLecteur()) {
            return;
        }
        Long userPoleId = SecurityUtils.currentUserPoleId();
        if (userPoleId == null || !userPoleId.equals(reforme.getPole().getId())) {
            throw new AccessDeniedException("Accès refusé aux actions de cette réforme");
        }
    }

    private void checkWriteAccess(Reforme reforme) {
        Role role = SecurityUtils.currentUserRole();
        if (role == Role.ADMIN) {
            return;
        }
        if (role == Role.CHEF_POLE || role == Role.ASSISTANT_TECHNIQUE) {
            Long userPoleId = SecurityUtils.currentUserPoleId();
            if (userPoleId != null && userPoleId.equals(reforme.getPole().getId())) {
                return;
            }
        }
        throw new AccessDeniedException("Rôle non autorisé à modifier les actions de cette réforme");
    }

    private User resolveUser(Long id) {
        if (id == null) {
            return null;
        }
        return userRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Utilisateur", id));
    }
}
