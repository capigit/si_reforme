package com.ctsprfp.backend.reformes;

import com.ctsprfp.backend.common.BaseEntity;
import com.ctsprfp.backend.referentiels.AxeStrategique;
import com.ctsprfp.backend.referentiels.StructurePorteuse;
import com.ctsprfp.backend.users.Pole;
import com.ctsprfp.backend.users.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "reformes")
public class Reforme extends BaseEntity {

    @Column(nullable = false, length = 255)
    private String intitule;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "axe_strategique_id")
    private AxeStrategique axeStrategique;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pole_id", nullable = false)
    private Pole pole;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "structure_porteuse_id")
    private StructurePorteuse structurePorteuse;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private User responsable;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin_prevue")
    private LocalDate dateFinPrevue;

    @Column(name = "date_fin_reelle")
    private LocalDate dateFinReelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private StatutReforme statut = StatutReforme.NON_DEMARREE;

    @Column(name = "niveau_avancement", nullable = false)
    @Builder.Default
    private Integer niveauAvancement = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;
}
