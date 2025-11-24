package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.ResidentDTO;
import com.dsi.backresidence.entities.Resident;

import java.util.List;

public interface ResidentService {
    Resident ajouterResident(ResidentDTO residentDTO);
    Resident modifierResident(Long id, ResidentDTO residentDTO);
    void supprimerResident(Long id);
    Resident obtenirResident(Long id);
    List<Resident> obtenirTousLesResidents();
    Resident associerResidentAAppartement(Long residentId, Long appartementId);
}