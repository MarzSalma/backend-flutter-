package com.dsi.backresidence.repository;

import com.dsi.backresidence.entities.Residence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResidenceRepository extends JpaRepository<Residence, Long> {
    Optional<Residence> findByNom(String nom);
}