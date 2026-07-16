package com.ctsprfp.backend.audit;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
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
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "utilisateur_id")
    private Long utilisateurId;

    @Column(nullable = false, length = 100)
    private String action;

    @Column(length = 100)
    private String entite;

    @Column(name = "entite_id")
    private Long entiteId;

    @Column(name = "date_action", nullable = false)
    @Builder.Default
    private Instant dateAction = Instant.now();

    @Column(columnDefinition = "TEXT")
    private String details;

    @Column(name = "adresse_ip", length = 64)
    private String adresseIp;
}
