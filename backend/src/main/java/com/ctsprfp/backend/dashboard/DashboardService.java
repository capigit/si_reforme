package com.ctsprfp.backend.dashboard;

import com.ctsprfp.backend.actions.ActionRepository;
import com.ctsprfp.backend.dashboard.dto.DashboardSummaryResponse;
import com.ctsprfp.backend.reformes.AxeProgressionProjection;
import com.ctsprfp.backend.reformes.PoleAvancementProjection;
import com.ctsprfp.backend.reformes.ReformeRepository;
import com.ctsprfp.backend.reformes.StatutCountProjection;
import com.ctsprfp.backend.security.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardService {

    private final ReformeRepository reformeRepository;
    private final ActionRepository actionRepository;

    public DashboardSummaryResponse getSummary(Long requestedPoleId) {
        Long poleId = resolveScope(requestedPoleId);

        long totalReformes = reformeRepository.countTotal(poleId);
        long totalActions = actionRepository.countTotal(poleId);
        double avancementMoyen = reformeRepository.averageAvancement(poleId);
        long actionsEnRetard = actionRepository.countEnRetard(poleId);

        var parStatut = reformeRepository.countGroupByStatut(poleId).stream()
                .map(this::toStatutCount)
                .toList();
        var parPole = reformeRepository.countGroupByPole(poleId).stream()
                .map(this::toPoleAvancement)
                .toList();
        var parAxe = reformeRepository.countGroupByAxe(poleId).stream()
                .map(this::toAxeProgression)
                .toList();

        return new DashboardSummaryResponse(
                totalReformes, totalActions, avancementMoyen, actionsEnRetard, parStatut, parPole, parAxe);
    }

    private Long resolveScope(Long requestedPoleId) {
        if (SecurityUtils.hasGlobalAccess() || SecurityUtils.isLecteur()) {
            return requestedPoleId;
        }
        Long userPoleId = SecurityUtils.currentUserPoleId();
        if (userPoleId == null) {
            throw new AccessDeniedException("Aucun pôle associé à votre compte");
        }
        return userPoleId;
    }

    private DashboardSummaryResponse.StatutCount toStatutCount(StatutCountProjection p) {
        return new DashboardSummaryResponse.StatutCount(p.getStatut(), p.getTotal());
    }

    private DashboardSummaryResponse.PoleAvancement toPoleAvancement(PoleAvancementProjection p) {
        return new DashboardSummaryResponse.PoleAvancement(p.getPoleId(), p.getPoleNom(), p.getTotal(), p.getAvancementMoyen());
    }

    private DashboardSummaryResponse.AxeProgression toAxeProgression(AxeProgressionProjection p) {
        return new DashboardSummaryResponse.AxeProgression(p.getAxeId(), p.getAxeNom(), p.getTotal(), p.getAvancementMoyen());
    }
}
