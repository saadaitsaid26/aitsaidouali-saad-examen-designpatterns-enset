package com.project.expedition.legacy;

import com.project.expedition.tarif.PolitiqueTarifaire;

/**
 * Adaptateur entre l'ancien calculateur et la stratégie tarifaire.
 * Le poids est converti en grammes, le résultat en centimes est converti en DH.
 */
public class AncienCalculateurAdapter implements PolitiqueTarifaire {

    private final AncienCalculateur ancien;

    public AncienCalculateurAdapter(AncienCalculateur ancien) {
        if (ancien == null) {
            throw new IllegalArgumentException("L'ancien calculateur est obligatoire");
        }
        this.ancien = ancien;
    }

    @Override
    public double cout(double poidsKg, double distanceKm) {
        if (poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        int grammes = (int) Math.round(poidsKg * 1000.0);
        long centimes = ancien.prixCentimes(grammes, distanceKm);
        return centimes / 100.0;
    }

    public AncienCalculateur getAncien() {
        return ancien;
    }
}
