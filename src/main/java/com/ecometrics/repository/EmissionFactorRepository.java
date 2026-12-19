
package com.ecometrics.repository;

import com.ecometrics.entity.EmissionFactor;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface EmissionFactorRepository
        extends JpaRepository<EmissionFactor, Integer> {

    Optional<EmissionFactor> findByCategoryAndUnit(
            String category,
            String unit
    );
}
