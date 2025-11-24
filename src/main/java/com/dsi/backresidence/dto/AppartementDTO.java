package com.dsi.backresidence.dto;

import com.dsi.backresidence.entities.EtatAppartement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppartementDTO {
    private Long id;

    @NotBlank(message = "Le numéro d'appartement est obligatoire")
    private String numero;

    @Positive(message = "La surface doit être positive")
    private Double surface;

    private EtatAppartement etat;

    @NotNull(message = "La résidence est obligatoire")
    private Long residenceId;  // ← Lien direct avec la résidence

    @NotNull(message = "Le numéro d'étage est obligatoire")
    private Integer numeroEtage;  // 0, 1, 2, 3, 4

    private Integer nombreResidents;
}