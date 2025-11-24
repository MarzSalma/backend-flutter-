package com.dsi.backresidence.repository;

import com.dsi.backresidence.entities.Etage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EtageRepository extends JpaRepository<Etage, Long> {
    List<Etage> findByResidenceId(Long residenceId);
    Optional<Etage> findByResidenceIdAndNumero(Long residenceId, Integer numero);
}