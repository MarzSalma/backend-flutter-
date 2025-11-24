package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.ResidenceDTO;
import com.dsi.backresidence.dto.ResidenceDetailDTO;
import com.dsi.backresidence.entities.Etage;
import com.dsi.backresidence.entities.Residence;

import java.util.List;

public interface ResidenceService {
    Residence creerResidence(ResidenceDTO residenceDTO);
    Residence modifierResidence(Long id, ResidenceDTO residenceDTO);
    void supprimerResidence(Long id);
    Residence obtenirResidence(Long id);
    ResidenceDetailDTO obtenirResidenceDetail(Long id);
    List<Residence> obtenirToutesLesResidences();
    Residence obtenirResidenceParNom(String nom);
    List<Etage> obtenirEtagesResidence(Long residenceId);
}