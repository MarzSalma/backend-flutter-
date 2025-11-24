package com.dsi.backresidence.service;

import com.dsi.backresidence.dto.ResidenceDTO;
import com.dsi.backresidence.dto.ResidenceDetailDTO;
import com.dsi.backresidence.entities.Etage;
import com.dsi.backresidence.entities.Residence;
import com.dsi.backresidence.exception.ResourceNotFoundException;
import com.dsi.backresidence.repository.ResidenceRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ResidenceServiceImpl implements ResidenceService {

    @Autowired
    private ResidenceRepository residenceRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public Residence creerResidence(ResidenceDTO residenceDTO) {
        // Validation: nom unique
        if (residenceRepository.findByNom(residenceDTO.getNom()).isPresent()) {
            throw new IllegalArgumentException("Une résidence avec ce nom existe déjà");
        }

        Residence residence = modelMapper.map(residenceDTO, Residence.class);

        // Valeur par défaut
        if (residence.getNombreEtages() == null) {
            residence.setNombreEtages(5);
        }

        return residenceRepository.save(residence);
    }

    @Override
    public Residence modifierResidence(Long id, ResidenceDTO residenceDTO) {
        Residence residence = residenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résidence non trouvée"));

        // Vérifier si le nouveau nom n'est pas déjà utilisé
        if (!residence.getNom().equals(residenceDTO.getNom())) {
            if (residenceRepository.findByNom(residenceDTO.getNom()).isPresent()) {
                throw new IllegalArgumentException("Ce nom est déjà utilisé");
            }
        }

        residence.setNom(residenceDTO.getNom());
        residence.setAdresse(residenceDTO.getAdresse());
        residence.setNombreEtages(residenceDTO.getNombreEtages());

        return residenceRepository.save(residence);
    }

    @Override
    public void supprimerResidence(Long id) {
        Residence residence = residenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résidence non trouvée"));

        if (!residence.getEtages().isEmpty()) {
            throw new IllegalArgumentException("Impossible de supprimer une résidence contenant des étages");
        }

        residenceRepository.delete(residence);
    }

    @Override
    public Residence obtenirResidence(Long id) {
        return residenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Résidence non trouvée"));
    }

    @Override
    public ResidenceDetailDTO obtenirResidenceDetail(Long id) {
        Residence residence = obtenirResidence(id);

        ResidenceDetailDTO dto = new ResidenceDetailDTO();
        dto.setId(residence.getId());
        dto.setNom(residence.getNom());
        dto.setAdresse(residence.getAdresse());
        dto.setNombreEtages(residence.getNombreEtages());
        dto.setNombreEtagesActuels(residence.getEtages().size());

        // Calculer le nombre total d'appartements
        int totalAppartements = residence.getEtages().stream()
                .mapToInt(etage -> etage.getAppartements().size())
                .sum();
        dto.setNombreAppartements(totalAppartements);

        return dto;
    }

    @Override
    public List<Residence> obtenirToutesLesResidences() {
        return residenceRepository.findAll();
    }

    @Override
    public Residence obtenirResidenceParNom(String nom) {
        return residenceRepository.findByNom(nom)
                .orElseThrow(() -> new ResourceNotFoundException("Résidence non trouvée: " + nom));
    }

    @Override
    public List<Etage> obtenirEtagesResidence(Long residenceId) {
        Residence residence = obtenirResidence(residenceId);
        return residence.getEtages();
    }
}