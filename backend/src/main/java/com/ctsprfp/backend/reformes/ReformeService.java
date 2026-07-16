package com.ctsprfp.backend.reformes;

import com.ctsprfp.backend.audit.AuditService;
import com.ctsprfp.backend.common.ResourceNotFoundException;
import com.ctsprfp.backend.referentiels.AxeStrategique;
import com.ctsprfp.backend.referentiels.AxeStrategiqueRepository;
import com.ctsprfp.backend.referentiels.StructurePorteuse;
import com.ctsprfp.backend.referentiels.StructurePorteuseRepository;
import com.ctsprfp.backend.reformes.dto.ReformeRequest;
import com.ctsprfp.backend.reformes.dto.ReformeResponse;
import com.ctsprfp.backend.security.SecurityUtils;
import com.ctsprfp.backend.users.Pole;
import com.ctsprfp.backend.users.PoleRepository;
import com.ctsprfp.backend.users.Role;
import com.ctsprfp.backend.users.User;
import com.ctsprfp.backend.users.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReformeService {

    private final ReformeRepository reformeRepository;
    private final PoleRepository poleRepository;
    private final AxeStrategiqueRepository axeRepository;
    private final StructurePorteuseRepository structureRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    public Page<ReformeResponse> list(Long poleId, StatutReforme statut, Long axeId, Pageable pageable) {
        Long effectivePoleId = resolveReadPoleId(poleId);
        return reformeRepository.search(effectivePoleId, statut, axeId, pageable).map(ReformeResponse::from);
    }

    /** Utilisé par le module de rapports/exports : mêmes règles de visibilité que {@link #list}, non paginé. */
    public java.util.List<Reforme> listEntitiesForExport(Long poleId, StatutReforme statut, Long axeId) {
        Long effectivePoleId = resolveReadPoleId(poleId);
        return reformeRepository.search(effectivePoleId, statut, axeId, Pageable.unpaged()).getContent();
    }

    private Long resolveReadPoleId(Long requestedPoleId) {
        return SecurityUtils.hasGlobalAccess() || SecurityUtils.isLecteur() ? requestedPoleId : requireScopePoleId();
    }

    public ReformeResponse get(Long id) {
        return ReformeResponse.from(getEntityChecked(id));
    }

    /** Entité complète avec vérification d'accès en lecture ; utilisé par le module de rapports/exports. */
    public Reforme getEntityChecked(Long id) {
        Reforme reforme = findEntity(id);
        checkReadAccess(reforme);
        return reforme;
    }

    Reforme findEntity(Long id) {
        return reformeRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Réforme", id));
    }

    @Transactional
    public ReformeResponse create(ReformeRequest request) {
        Long poleId = resolveWritePoleId(request.poleId());
        Reforme reforme = Reforme.builder()
                .intitule(request.intitule())
                .description(request.description())
                .axeStrategique(resolveAxe(request.axeStrategiqueId()))
                .pole(resolvePole(poleId))
                .structurePorteuse(resolveStructure(request.structurePorteuseId()))
                .responsable(resolveUser(request.responsableId()))
                .dateDebut(request.dateDebut())
                .dateFinPrevue(request.dateFinPrevue())
                .dateFinReelle(request.dateFinReelle())
                .statut(request.statut())
                .niveauAvancement(request.niveauAvancement())
                .createdBy(resolveUser(SecurityUtils.currentUserId()))
                .build();
        reforme = reformeRepository.save(reforme);
        auditService.log("CREATE_REFORME", "Reforme", reforme.getId(), reforme.getIntitule());
        return ReformeResponse.from(reforme);
    }

    @Transactional
    public ReformeResponse update(Long id, ReformeRequest request) {
        Reforme reforme = findEntity(id);
        checkWriteAccess(reforme);
        Long poleId = resolveWritePoleId(request.poleId());

        reforme.setIntitule(request.intitule());
        reforme.setDescription(request.description());
        reforme.setAxeStrategique(resolveAxe(request.axeStrategiqueId()));
        reforme.setPole(resolvePole(poleId));
        reforme.setStructurePorteuse(resolveStructure(request.structurePorteuseId()));
        reforme.setResponsable(resolveUser(request.responsableId()));
        reforme.setDateDebut(request.dateDebut());
        reforme.setDateFinPrevue(request.dateFinPrevue());
        reforme.setDateFinReelle(request.dateFinReelle());
        reforme.setStatut(request.statut());
        reforme.setNiveauAvancement(request.niveauAvancement());

        auditService.log("UPDATE_REFORME", "Reforme", reforme.getId(), reforme.getIntitule());
        return ReformeResponse.from(reforme);
    }

    private void checkReadAccess(Reforme reforme) {
        if (SecurityUtils.hasGlobalAccess() || SecurityUtils.isLecteur()) {
            return;
        }
        Long userPoleId = SecurityUtils.currentUserPoleId();
        if (userPoleId == null || !userPoleId.equals(reforme.getPole().getId())) {
            throw new AccessDeniedException("Accès refusé à cette réforme");
        }
    }

    private void checkWriteAccess(Reforme reforme) {
        Role role = SecurityUtils.currentUserRole();
        if (role == Role.ADMIN) {
            return;
        }
        if (role == Role.CHEF_POLE) {
            Long userPoleId = SecurityUtils.currentUserPoleId();
            if (userPoleId != null && userPoleId.equals(reforme.getPole().getId())) {
                return;
            }
        }
        throw new AccessDeniedException("Seul un administrateur ou le chef du pôle concerné peut modifier cette réforme");
    }

    /** ADMIN peut choisir le pôle ; CHEF_POLE est contraint à son propre pôle. */
    private Long resolveWritePoleId(Long requestedPoleId) {
        Role role = SecurityUtils.currentUserRole();
        if (role == Role.ADMIN) {
            return requestedPoleId;
        }
        if (role == Role.CHEF_POLE) {
            Long userPoleId = requireScopePoleId();
            if (!userPoleId.equals(requestedPoleId)) {
                throw new AccessDeniedException("Vous ne pouvez créer/modifier des réformes que pour votre pôle");
            }
            return userPoleId;
        }
        throw new AccessDeniedException("Rôle non autorisé à créer/modifier des réformes");
    }

    private Long requireScopePoleId() {
        Long poleId = SecurityUtils.currentUserPoleId();
        if (poleId == null) {
            throw new AccessDeniedException("Aucun pôle associé à votre compte");
        }
        return poleId;
    }

    private Pole resolvePole(Long id) {
        return poleRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Pôle", id));
    }

    private AxeStrategique resolveAxe(Long id) {
        if (id == null) {
            return null;
        }
        return axeRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Axe stratégique", id));
    }

    private StructurePorteuse resolveStructure(Long id) {
        if (id == null) {
            return null;
        }
        return structureRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Structure porteuse", id));
    }

    private User resolveUser(Long id) {
        if (id == null) {
            return null;
        }
        return userRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("Utilisateur", id));
    }
}
