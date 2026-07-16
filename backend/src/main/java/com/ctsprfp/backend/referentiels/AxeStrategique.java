package com.ctsprfp.backend.referentiels;

import com.ctsprfp.backend.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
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
@Table(name = "axes_strategiques")
public class AxeStrategique extends BaseEntity {

    @Column(nullable = false, unique = true, length = 200)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;
}
