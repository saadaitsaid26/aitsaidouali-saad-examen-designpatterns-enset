package com.project.expedition.tarif;

/**
 * Tarif standard : 5 + 0,08 × distance + 1,50 × poids.
 */
public class TarifStandard implements PolitiqueTarifaire {

    @Override
    public double cout(double poidsKg, double distanceKm) {
        verifier(poidsKg, distanceKm);
        return 5.0 + 0.08 * distanceKm + 1.50 * poidsKg;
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
