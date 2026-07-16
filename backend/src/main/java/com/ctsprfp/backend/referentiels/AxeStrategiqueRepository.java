package com.ctsprfp.backend.referentiels;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AxeStrategiqueRepository extends JpaRepository<AxeStrategique, Long> {

    boolean existsByNomIgnoreCase(String nom);
}
