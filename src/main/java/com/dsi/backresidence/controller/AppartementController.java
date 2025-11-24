package com.dsi.backresidence.controller;

import com.dsi.backresidence.dto.AppartementDTO;
import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.Resident;
import com.dsi.backresidence.service.AppartementServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/appartements")
@CrossOrigin(origins = "*", maxAge = 3600)
public class AppartementController {

    @Autowired
    private AppartementServiceImpl appartementService;

    // Helper: mapping entité -> DTO
    private AppartementDTO toDTO(Appartement appartement) {
        return new AppartementDTO(
                appartement.getId(),
                appartement.getNumero(),
                appartement.getSurface(),
                appartement.getEtat(),
                appartement.getEtage() != null && appartement.getEtage().getResidence() != null
                        ? appartement.getEtage().getResidence().getId() : null,
                appartement.getEtage() != null ? appartement.getEtage().getNumero() : null,
                appartement.getResidents() != null ? appartement.getResidents().size() : 0
        );
    }

    @PostMapping
    public ResponseEntity<?> creerAppartement(@Valid @RequestBody AppartementDTO appartementDTO) {
        try {
            Appartement appartement = appartementService.creerAppartement(appartementDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(toDTO(appartement));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la création de l'appartement: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> modifierAppartement(
            @PathVariable Long id,
            @Valid @RequestBody AppartementDTO appartementDTO) {
        try {
            Appartement appartement = appartementService.modifierAppartement(id, appartementDTO);
            return ResponseEntity.ok(toDTO(appartement));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerAppartement(@PathVariable Long id) {
        try {
            appartementService.supprimerAppartement(id);
            return ResponseEntity.ok(Map.of("message", "Appartement supprimé avec succès"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la suppression"));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> obtenirAppartement(@PathVariable Long id) {
        try {
            Appartement appartement = appartementService.obtenirAppartement(id);
            return ResponseEntity.ok(toDTO(appartement));
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping
    public ResponseEntity<List<AppartementDTO>> obtenirTousLesAppartements() {
        List<Appartement> appartements = appartementService.obtenirTousLesAppartements();
        List<AppartementDTO> dtos = appartements.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/libres")
    public ResponseEntity<List<AppartementDTO>> obtenirAppartementsLibres() {
        List<Appartement> appartements = appartementService.obtenirAppartementsLibres();
        List<AppartementDTO> dtos = appartements.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/occupes")
    public ResponseEntity<List<AppartementDTO>> obtenirAppartementsOccupes() {
        List<Appartement> appartements = appartementService.obtenirAppartementsOccupes();
        List<AppartementDTO> dtos = appartements.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}/residents")
    public ResponseEntity<?> obtenirResidentsAppartement(@PathVariable Long id) {
        try {
            List<Resident> residents = appartementService.obtenirResidentsAppartement(id);
            return ResponseEntity.ok(residents);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/residence/{residenceId}")
    public ResponseEntity<?> obtenirAppartementsParResidence(@PathVariable Long residenceId) {
        try {
            List<Appartement> appartements = appartementService.obtenirAppartementsParResidence(residenceId);
            List<AppartementDTO> dtos = appartements.stream().map(this::toDTO).collect(Collectors.toList());
            return ResponseEntity.ok(dtos);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/refresh-states")
    public ResponseEntity<?> refreshAllAppartementStates() {
        try {
            List<Appartement> appartements = appartementService.obtenirTousLesAppartements();
            for (Appartement app : appartements) {
                app.mettreAJourEtat();
            }
            return ResponseEntity.ok(Map.of("message", "États mis à jour avec succès", "count", appartements.size()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Erreur lors de la mise à jour des états"));
        }
    }
}