package com.ctsprfp.backend.actions;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActionRepository extends JpaRepository<Action, Long> {

    List<Action> findByReformeIdOrderByEcheanceAsc(Long reformeId);

    @Query("SELECT COUNT(a) FROM Action a WHERE (:poleId IS NULL OR a.reforme.pole.id = :poleId)")
    long countTotal(@Param("poleId") Long poleId);

    @Query("""
            SELECT COUNT(a) FROM Action a
            WHERE (:poleId IS NULL OR a.reforme.pole.id = :poleId)
            AND a.etatExecution = com.ctsprfp.backend.actions.EtatExecution.EN_RETARD
            """)
    long countEnRetard(@Param("poleId") Long poleId);
}
