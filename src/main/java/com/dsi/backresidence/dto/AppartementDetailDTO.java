package com.dsi.backresidence.dto;

import com.dsi.backresidence.entities.EtatAppartement;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppartementDetailDTO {
    private Long id;
    private String numero;
    private Double surface;
    private EtatAppartement etat;
    private Integer capaciteMax;
    private Integer nombreResidents;
    private List<ResidentDTO> residents = new ArrayList<>();
}