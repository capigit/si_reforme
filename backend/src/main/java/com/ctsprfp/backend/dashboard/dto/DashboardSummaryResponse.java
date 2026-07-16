package com.ctsprfp.backend.dashboard.dto;

import com.ctsprfp.backend.reformes.StatutReforme;
import java.util.List;

public record DashboardSummaryResponse(
        long totalReformes,
        long totalActions,
        double avancementMoyen,
        long actionsEnRetard,
        List<StatutCount> reformesParStatut,
        List<PoleAvancement> reformesParPole,
        List<AxeProgression> progressionParAxe
) {
    public record StatutCount(StatutReforme statut, long total) {
    }

    public record PoleAvancement(Long poleId, String poleNom, long total, double avancementMoyen) {
    }

    public record AxeProgression(Long axeId, String axeNom, long total, double avancementMoyen) {
    }
}
