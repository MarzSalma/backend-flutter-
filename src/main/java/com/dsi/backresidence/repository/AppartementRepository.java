package com.dsi.backresidence.repository;

import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.EtatAppartement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AppartementRepository extends JpaRepository<Appartement, Long> {
    List<Appartement> findByEtageId(Long etageId);
    List<Appartement> findByEtat(EtatAppartement etat);
    List<Appartement> findByEtage_Residence_Id(Long residenceId);
}