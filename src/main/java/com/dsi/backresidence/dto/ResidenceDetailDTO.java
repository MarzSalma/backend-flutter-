package com.dsi.backresidence.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResidenceDetailDTO {
    private Long id;
    private String nom;
    private String adresse;
    private Integer nombreEtages;
    private Integer nombreEtagesActuels; // Nombre d'étages créés
    private Integer nombreAppartements; // Total d'appartements
}