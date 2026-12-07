package com.project.expedition.tarif;

/**
 * Décorateur d'une politique tarifaire : ajoute un montant fixe et un libellé.
 * Les options sont cumulables en enveloppant successivement la politique courante.
 */
public class OptionTarifaire implements PolitiqueTarifaire {

    private final PolitiqueTarifaire delegue;
    private final String libelle;
    private final double montant;

    public OptionTarifaire(PolitiqueTarifaire delegue, String libelle, double montant) {
        if (delegue == null) {
            throw new IllegalArgumentException("La politique déléguée est obligatoire");
        }
        if (libelle == null || libelle.isBlank()) {
            throw new IllegalArgumentException("Le libellé de l'option est obligatoire");
        }
        if (montant < 0) {
            throw new IllegalArgumentException("Le montant de l'option doit être positif ou nul");
        }
        this.delegue = delegue;
        this.libelle = libelle;
        this.montant = montant;
    }

    @Override
    public double cout(double poidsKg, double distanceKm) {
        return delegue.cout(poidsKg, distanceKm) + montant;
    }

    public String getLibelle() {
        return libelle;
    }

    public double getMontant() {
        return montant;
    }

    public PolitiqueTarifaire getDelegue() {
        return delegue;
    }
}
