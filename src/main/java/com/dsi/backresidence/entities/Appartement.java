package com.dsi.backresidence.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;



@Entity
@Table(name = "appartements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Appartement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero; // Format: 1A, 1B, 2A, 2B...

    @Column(name = "surface_m2")
    private Double surface;

    @Enumerated(EnumType.STRING)
    private EtatAppartement etat = EtatAppartement.LIBRE; // LIBRE ou OCCUPE

    @ManyToOne
    @JoinColumn(name = "etage_id", nullable = false)
    private Etage etage;

    @OneToMany(mappedBy = "appartement", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Resident> residents = new ArrayList<>();

    @Column(name = "capacite_max")
    private Integer capaciteMax = 5; // Max 5 personnes

    // Getters et Setters
    public boolean peutAccueillirResident() {
        return residents.size() < capaciteMax;
    }

    public void mettreAJourEtat() {
        this.etat = residents.isEmpty() ? EtatAppartement.LIBRE : EtatAppartement.OCCUPE;
    }
}
