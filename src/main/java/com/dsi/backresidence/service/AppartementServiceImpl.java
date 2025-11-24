package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.AppartementDTO;
import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.Etage;
import com.dsi.backresidence.entities.EtatAppartement;
import com.dsi.backresidence.entities.Residence;
import com.dsi.backresidence.entities.Resident;
import com.dsi.backresidence.exception.ResourceNotFoundException;
import com.dsi.backresidence.repository.AppartementRepository;
import com.dsi.backresidence.repository.EtageRepository;
import com.dsi.backresidence.repository.ResidenceRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AppartementServiceImpl implements AppartementService {

    @Autowired
    private AppartementRepository appartementRepository;

    @Autowired
    private EtageRepository etageRepository;

    @Autowired
    private ResidenceRepository residenceRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Appartement creerAppartement(AppartementDTO appartementDTO) {
        // Vérifier que la résidence existe
        Residence residence = residenceRepository.findById(appartementDTO.getResidenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Résidence non trouvée"));

        // Vérifier que le numéro d'étage est valide
        if (appartementDTO.getNumeroEtage() < 0 ||
                appartementDTO.getNumeroEtage() >= residence.getNombreEtages()) {
            throw new IllegalArgumentException("Numéro d'étage invalide (0-" +
                    (residence.getNombreEtages() - 1) + ")");
        }

        // Trouver ou créer l'étage
        Etage etage = etageRepository.findByResidenceIdAndNumero(
                residence.getId(),
                appartementDTO.getNumeroEtage()
        ).orElseGet(() -> {
            Etage nouvelEtage = new Etage();
            nouvelEtage.setNumero(appartementDTO.getNumeroEtage());
            nouvelEtage.setResidence(residence);
            return etageRepository.save(nouvelEtage);
        });

        // Validation: max 2 appartements par étage
        if (etage.getAppartements().size() >= 2) {
            throw new IllegalArgumentException("Étage plein (2 appartements max)");
        }

        // Créer l'appartement
        Appartement appartement = new Appartement();
        appartement.setNumero(appartementDTO.getNumero());
        appartement.setSurface(appartementDTO.getSurface());
        appartement.setEtage(etage);
        appartement.setEtat(EtatAppartement.LIBRE);
        appartement.setCapaciteMax(5);

        return appartementRepository.save(appartement);
    }

    @Override
    public Appartement modifierAppartement(Long id, AppartementDTO appartementDTO) {
        Appartement appartement = appartementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));

        appartement.setNumero(appartementDTO.getNumero());
        appartement.setSurface(appartementDTO.getSurface());

        // Si l'état est fourni dans le DTO, l'appliquer
        if (appartementDTO.getEtat() != null) {
            appartement.setEtat(appartementDTO.getEtat());
        } else {
            // Sinon, mettre à jour automatiquement selon les résidents
            mettreAJourEtatAppartement(appartement);
        }

        return appartementRepository.save(appartement);
    }

    // Méthode helper pour mettre à jour l'état automatiquement
    private void mettreAJourEtatAppartement(Appartement appartement) {
        if (appartement.getResidents() == null || appartement.getResidents().isEmpty()) {
            appartement.setEtat(EtatAppartement.LIBRE);
        } else {
            appartement.setEtat(EtatAppartement.OCCUPE);
        }
    }

    @Override
    public void supprimerAppartement(Long id) {
        Appartement appartement = appartementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));

        if (!appartement.getResidents().isEmpty()) {
            throw new IllegalArgumentException("Impossible de supprimer un appartement occupé");
        }

        appartementRepository.delete(appartement);
    }

    @Override
    public Appartement obtenirAppartement(Long id) {
        return appartementRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));
    }

    @Override
    public List<Appartement> obtenirTousLesAppartements() {
        return appartementRepository.findAll();
    }

    @Override
    public List<Appartement> obtenirAppartementsLibres() {
        return appartementRepository.findByEtat(EtatAppartement.LIBRE);
    }

    @Override
    public List<Appartement> obtenirAppartementsOccupes() {
        return appartementRepository.findByEtat(EtatAppartement.OCCUPE);
    }

    @Override
    public List<Resident> obtenirResidentsAppartement(Long appartementId) {
        Appartement appartement = appartementRepository.findById(appartementId)
                .orElseThrow(() -> new ResourceNotFoundException("Appartement non trouvé"));
        return appartement.getResidents();
    }

    // Nouvelle méthode : Obtenir appartements par résidence
    public List<Appartement> obtenirAppartementsParResidence(Long residenceId) {
        return appartementRepository.findByEtage_Residence_Id(residenceId);
    }
}