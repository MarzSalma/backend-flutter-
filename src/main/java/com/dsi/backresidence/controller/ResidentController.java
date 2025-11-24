package com.dsi.backresidence.controller;

import com.dsi.backresidence.dto.ResidentDTO;
import com.dsi.backresidence.entities.Resident;
import com.dsi.backresidence.service.ResidentService;
import jakarta.validation.Valid;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/residents")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResidentController {

    @Autowired
    private ResidentService residentService;

    @Autowired
    private ModelMapper modelMapper;

    // Helper: Convertir Resident → ResidentDTO
    private ResidentDTO toDTO(Resident resident) {
        ResidentDTO dto = new ResidentDTO();
        dto.setId(resident.getId());
        dto.setNom(resident.getNom());
        dto.setPrenom(resident.getPrenom());
        dto.setEmail(resident.getEmail());
        dto.setTelephone(resident.getTelephone());
        dto.setDateNaissance(resident.getDateNaissance());
        dto.setAppartementId(resident.getAppartement() != null ? resident.getAppartement().getId() : null);
        return dto;
    }

    @PostMapping
    public ResponseEntity<?> ajouterResident(@Valid @RequestBody ResidentDTO residentDTO) {
        try {
            Resident resident = residentService.ajouterResident(residentDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(resident));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'ajout du résident: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifierResident(
            @PathVariable Long id,
            @Valid @RequestBody ResidentDTO residentDTO) {
        try {
            Resident resident = residentService.modifierResident(id, residentDTO);
            return ResponseEntity.ok(toDTO(resident));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerResident(@PathVariable Long id) {
        try {
            residentService.supprimerResident(id);
            return ResponseEntity.ok(Map.of("message", "Résident supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenirResident(@PathVariable Long id) {
        try {
            Resident resident = residentService.obtenirResident(id);
            return ResponseEntity.ok(toDTO(resident));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<ResidentDTO>> obtenirTousLesResidents() {
        List<Resident> residents = residentService.obtenirTousLesResidents();
        List<ResidentDTO> dtos = residents.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @PostMapping("/{residentId}/appartement/{appartementId}")
    public ResponseEntity<?> associerAppartement(
            @PathVariable Long residentId,
            @PathVariable Long appartementId) {
        try {
            Resident resident = residentService.associerResidentAAppartement(residentId, appartementId);
            return ResponseEntity.ok(toDTO(resident));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de l'association: " + e.getMessage()));
        }
    }
}