package com.dsi.backresidence.repository;

import com.dsi.backresidence.entities.Resident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ResidentRepository extends JpaRepository<Resident, Long> {
    List<Resident> findByAppartementId(Long appartementId);
    Optional<Resident> findByEmail(String email);
    List<Resident> findByAppartement_Etage_Residence_Id(Long residenceId);
}
