package com.project.expedition.model;

/**
 * Colis à expédier, caractérisé par une référence et un poids strictement positif.
 */
public class Colis {

    private final String reference;
    private final double poidsKg;

    public Colis(double poidsKg) {
        this("COLIS-1", poidsKg);
    }

    public Colis(String reference, double poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence du colis est obligatoire");
        }
        if (poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit être strictement positif");
        }
        this.reference = reference.trim();
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public double getPoidsKg() {
        return poidsKg;
    }
}
