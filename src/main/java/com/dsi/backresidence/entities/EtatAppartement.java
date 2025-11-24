package com.dsi.backresidence.entities;

public enum EtatAppartement {
    LIBRE("Libre"),
    OCCUPE("Occupé");

    private final String label;

    EtatAppartement(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}