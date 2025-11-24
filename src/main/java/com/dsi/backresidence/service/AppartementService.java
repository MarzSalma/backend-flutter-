package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.AppartementDTO;
import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.Resident;

import java.util.List;

public interface AppartementService {
    Appartement creerAppartement(AppartementDTO appartementDTO);
    Appartement modifierAppartement(Long id, AppartementDTO appartementDTO);
    void supprimerAppartement(Long id);
    Appartement obtenirAppartement(Long id);
    List<Appartement> obtenirTousLesAppartements();
    List<Appartement> obtenirAppartementsLibres();
    List<Appartement> obtenirAppartementsOccupes();
    List<Resident> obtenirResidentsAppartement(Long appartementId);
    List<Appartement> obtenirAppartementsParResidence(Long residenceId); // ← NOUVEAU
}