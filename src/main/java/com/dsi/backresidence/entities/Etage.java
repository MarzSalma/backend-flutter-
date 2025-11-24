package com.dsi.backresidence.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "etages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Etage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "numero_etage")
    private Integer numero; // 1 à 6

    @ManyToOne
    @JoinColumn(name = "residence_id", nullable = false)
    private Residence residence;

    @OneToMany(mappedBy = "etage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appartement> appartements = new ArrayList<>();

    // Getters et Setters
}
