package com.dsi.backresidence.controller;

import com.dsi.backresidence.dto.ResidenceDTO;
import com.dsi.backresidence.dto.ResidenceDetailDTO;
import com.dsi.backresidence.entities.Appartement;
import com.dsi.backresidence.entities.Etage;
import com.dsi.backresidence.entities.Residence;
import com.dsi.backresidence.service.AppartementServiceImpl;
import com.dsi.backresidence.service.ResidenceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/residences")
@CrossOrigin(origins = "*", maxAge = 3600)
public class ResidenceController {

    @Autowired
    private ResidenceService residenceService;


    @Autowired
    private AppartementServiceImpl appartementService;

    /**
     * Créer une nouvelle résidence
     */
    @PostMapping
    public ResponseEntity<?> creerResidence(@Valid @RequestBody ResidenceDTO residenceDTO) {
        try {
            Residence residence = residenceService.creerResidence(residenceDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(residence);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erreur lors de la création de la résidence");
        }
    }

    /**
     * Modifier une résidence existante
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> modifierResidence(
            @PathVariable Long id,
            @Valid @RequestBody ResidenceDTO residenceDTO) {
        try {
            Residence residence = residenceService.modifierResidence(id, residenceDTO);
            return ResponseEntity.ok(residence);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Supprimer une résidence
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> supprimerResidence(@PathVariable Long id) {
        try {
            residenceService.supprimerResidence(id);
            return ResponseEntity.ok("Résidence supprimée avec succès");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * Obtenir une résidence par ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> obtenirResidence(@PathVariable Long id) {
        try {
            Residence residence = residenceService.obtenirResidence(id);
            return ResponseEntity.ok(residence);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtenir les détails complets d'une résidence
     */
    @GetMapping("/{id}/details")
    public ResponseEntity<?> obtenirResidenceDetail(@PathVariable Long id) {
        try {
            ResidenceDetailDTO details = residenceService.obtenirResidenceDetail(id);
            return ResponseEntity.ok(details);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtenir toutes les résidences
     */
    @GetMapping
    public ResponseEntity<List<Residence>> obtenirToutesLesResidences() {
        List<Residence> residences = residenceService.obtenirToutesLesResidences();
        return ResponseEntity.ok(residences);
    }

    /**
     * Obtenir une résidence par nom
     */
    @GetMapping("/nom/{nom}")
    public ResponseEntity<?> obtenirResidenceParNom(@PathVariable String nom) {
        try {
            Residence residence = residenceService.obtenirResidenceParNom(nom);
            return ResponseEntity.ok(residence);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Obtenir tous les étages d'une résidence
     */
    @GetMapping("/{id}/etages")
    public ResponseEntity<?> obtenirEtagesResidence(@PathVariable Long id) {
        try {
            List<Etage> etages = residenceService.obtenirEtagesResidence(id);
            return ResponseEntity.ok(etages);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/appartements")
    public ResponseEntity<?> obtenirAppartementsResidence(@PathVariable Long id) {
        try {
            List<Appartement> appartements = appartementService.obtenirAppartementsParResidence(id);
            return ResponseEntity.ok(appartements);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

}