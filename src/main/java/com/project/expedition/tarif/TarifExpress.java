package com.project.expedition.tarif;

/**
 * Tarif express : 10 + 0,12 × distance + 2 × poids.
 */
public class TarifExpress implements PolitiqueTarifaire {

    @Override
    public double cout(double poidsKg, double distanceKm) {
        verifier(poidsKg, distanceKm);
        return 10.0 + 0.12 * distanceKm + 2.0 * poidsKg;
    }

    private static void verifier(double poidsKg, double distanceKm) {
        if (poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
    }
}
