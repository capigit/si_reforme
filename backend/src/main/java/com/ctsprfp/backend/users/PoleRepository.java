package com.ctsprfp.backend.users;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PoleRepository extends JpaRepository<Pole, Long> {

    boolean existsByNomIgnoreCase(String nom);
}
