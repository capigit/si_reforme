package com.ctsprfp.backend.actions;

import com.ctsprfp.backend.common.BaseEntity;
import com.ctsprfp.backend.reformes.Reforme;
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
@Table(name = "actions")
public class Action extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reforme_id", nullable = false)
    private Reforme reforme;

    @Column(nullable = false, length = 255)
    private String intitule;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_id")
    private User responsable;

    @Column
    private LocalDate echeance;

    @Column(name = "indicateur_associe", length = 255)
    private String indicateurAssocie;

    @Enumerated(EnumType.STRING)
    @Column(name = "etat_execution", nullable = false, length = 30)
    @Builder.Default
    private EtatExecution etatExecution = EtatExecution.NON_DEMARREE;

    @Column(columnDefinition = "TEXT")
    private String commentaires;
}
