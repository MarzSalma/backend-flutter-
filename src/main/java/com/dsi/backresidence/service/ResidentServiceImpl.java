package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.ResidentDTO;
import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.Resident;

import com.dsi.backresidence.exception.ResourceNotFoundException;
import com.dsi.backresidence.repository.AppartementRepository;
import com.dsi.backresidence.repository.ResidentRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ResidentServiceImpl implements ResidentService {

    @Autowired
    private ResidentRepository residentRepository;

    @Autowired
    private AppartementRepository appartementRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Resident ajouterResident(ResidentDTO residentDTO) {
        if (residentRepository.findByEmail(residentDTO.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email déjà utilisé");
        }

        Resident resident = new Resident();
        resident.setNom(residentDTO.getNom());
        resident.setPrenom(residentDTO.getPrenom());
        resident.setEmail(residentDTO.getEmail());
        resident.setTelephone(residentDTO.getTelephone());
        resident.setDateNaissance(residentDTO.getDateNaissance());
        resident.setDateEntree(LocalDate.now());

        Appartement appartement = null;
        if (residentDTO.getAppartementId() != null) {
            appartement = appartementRepository.findById(residentDTO.getAppartementId())
                    .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));
            if (!appartement.peutAccueillirResident()) {
                throw new IllegalArgumentException("Appartement plein (5 personnes max)");
            }
            // Associer sans sauvegarder l'appartement avant (évite cascade + double insert)
            resident.setAppartement(appartement);
            appartement.getResidents().add(resident); // Maintenir la cohérence mémoire
        }

        Resident saved = residentRepository.save(resident); // Première et unique insertion

        if (appartement != null) {
            appartement.mettreAJourEtat();
            appartementRepository.save(appartement); // Mise à jour état persistée
        }

        System.out.println("[RESIDENT] Ajout OK id=" + saved.getId() + " email=" + saved.getEmail() +
                (appartement != null ? " appt=" + appartement.getNumero() : " appt=NULL"));
        return saved;
    }

    @Override
    public Resident modifierResident(Long id, ResidentDTO residentDTO) {
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résident non trouvé"));

        Appartement ancienAppartement = resident.getAppartement();
        Long nouvelAppartementId = residentDTO.getAppartementId();

        // Mise à jour des champs simples
        resident.setNom(residentDTO.getNom());
        resident.setPrenom(residentDTO.getPrenom());
        resident.setTelephone(residentDTO.getTelephone());
        resident.setDateNaissance(residentDTO.getDateNaissance());

        Appartement nouvelAppartement = null;
        boolean appartementChange = false;

        if (nouvelAppartementId != null) {
            if (ancienAppartement == null || !ancienAppartement.getId().equals(nouvelAppartementId)) {
                nouvelAppartement = appartementRepository.findById(nouvelAppartementId)
                        .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));
                if (!nouvelAppartement.peutAccueillirResident()) {
                    throw new IllegalArgumentException("Appartement plein (5 personnes max)");
                }
                appartementChange = true;
            }
        } else if (ancienAppartement != null) {
            appartementChange = true; // On dissocie le résident
        }

        if (appartementChange) {
            // Retirer du précédent
            if (ancienAppartement != null) {
                ancienAppartement.getResidents().remove(resident);
                ancienAppartement.mettreAJourEtat();
                appartementRepository.save(ancienAppartement);
                resident.setAppartement(null);
            }
            // Associer au nouveau
            if (nouvelAppartement != null) {
                resident.setAppartement(nouvelAppartement);
                nouvelAppartement.getResidents().add(resident);
            }
        }

        Resident saved = residentRepository.save(resident);

        if (nouvelAppartement != null) {
            nouvelAppartement.mettreAJourEtat();
            appartementRepository.save(nouvelAppartement);
        }

        System.out.println("[RESIDENT] Modif id=" + saved.getId() + " email=" + saved.getEmail() +
                " appt=" + (saved.getAppartement() != null ? saved.getAppartement().getNumero() : "NULL"));
        return saved;
    }

    @Override
    public void supprimerResident(Long id) {
        Resident resident = residentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résident non trouvé"));

        Appartement appartement = resident.getAppartement();
        if (appartement != null) {
            appartement.getResidents().remove(resident);
            appartement.mettreAJourEtat();
            appartementRepository.save(appartement);
        }

        residentRepository.delete(resident);
        System.out.println("[RESIDENT] Suppression id=" + id);
    }

    @Override
    public Resident associerResidentAAppartement(Long residentId, Long appartementId) {
        Resident resident = residentRepository.findById(residentId)
                .orElseThrow(() -> new ResourceNotFoundException("Résident non trouvé"));
        Appartement appartement = appartementRepository.findById(appartementId)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));

        if (!appartement.peutAccueillirResident()) {
            throw new IllegalArgumentException("Appartement plein (5 personnes max)");
        }

        // Si déjà dans un autre appartement, l'en retirer
        Appartement ancien = resident.getAppartement();
        if (ancien != null && !ancien.getId().equals(appartementId)) {
            ancien.getResidents().remove(resident);
            ancien.mettreAJourEtat();
            appartementRepository.save(ancien);
        }

        resident.setAppartement(appartement);
        if (!appartement.getResidents().contains(resident)) {
            appartement.getResidents().add(resident);
        }
        Resident saved = residentRepository.save(resident);

        appartement.mettreAJourEtat();
        appartementRepository.save(appartement);

        System.out.println("[RESIDENT] Association id=" + saved.getId() + " -> appt=" + appartement.getNumero());
        return saved;
    }

    @Override
    public Resident obtenirResident(Long id) {
        return residentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résident non trouvé"));
    }

    @Override
    public List<Resident> obtenirTousLesResidents() {
        return residentRepository.findAll();
    }
}
