package com.ctsprfp.backend.reformes;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReformeRepository extends JpaRepository<Reforme, Long> {

    @Query("""
            SELECT r FROM Reforme r
            WHERE (:poleId IS NULL OR r.pole.id = :poleId)
            AND (:statut IS NULL OR r.statut = :statut)
            AND (:axeId IS NULL OR r.axeStrategique.id = :axeId)
            """)
    Page<Reforme> search(
            @Param("poleId") Long poleId,
            @Param("statut") StatutReforme statut,
            @Param("axeId") Long axeId,
            Pageable pageable
    );

    @Query("SELECT COUNT(r) FROM Reforme r WHERE (:poleId IS NULL OR r.pole.id = :poleId)")
    long countTotal(@Param("poleId") Long poleId);

    @Query("SELECT COALESCE(AVG(r.niveauAvancement), 0) FROM Reforme r WHERE (:poleId IS NULL OR r.pole.id = :poleId)")
    Double averageAvancement(@Param("poleId") Long poleId);

    @Query("""
            SELECT r.statut as statut, COUNT(r) as total
            FROM Reforme r
            WHERE (:poleId IS NULL OR r.pole.id = :poleId)
            GROUP BY r.statut
            """)
    List<StatutCountProjection> countGroupByStatut(@Param("poleId") Long poleId);

    @Query("""
            SELECT r.pole.id as poleId, r.pole.nom as poleNom, COUNT(r) as total,
                   COALESCE(AVG(r.niveauAvancement), 0) as avancementMoyen
            FROM Reforme r
            WHERE (:poleId IS NULL OR r.pole.id = :poleId)
            GROUP BY r.pole.id, r.pole.nom
            """)
    List<PoleAvancementProjection> countGroupByPole(@Param("poleId") Long poleId);

    @Query("""
            SELECT a.id as axeId, a.nom as axeNom, COUNT(r) as total,
                   COALESCE(AVG(r.niveauAvancement), 0) as avancementMoyen
            FROM Reforme r JOIN r.axeStrategique a
            WHERE (:poleId IS NULL OR r.pole.id = :poleId)
            GROUP BY a.id, a.nom
            """)
    List<AxeProgressionProjection> countGroupByAxe(@Param("poleId") Long poleId);
}
