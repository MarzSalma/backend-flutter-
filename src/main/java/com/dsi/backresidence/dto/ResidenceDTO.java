package com.dsi.backresidence.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResidenceDTO {
    private Long id;

    @NotBlank(message = "Le nom de la résidence est obligatoire")
    private String nom;

    private String adresse;

    @Min(value = 1, message = "Le nombre d'étages doit être au moins 1")
    private Integer nombreEtages = 5;
}