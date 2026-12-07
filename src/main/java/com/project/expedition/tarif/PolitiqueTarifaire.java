package com.project.expedition.tarif;

/**
 * Stratégie de calcul du coût d'un tronçon.
 */
public interface PolitiqueTarifaire {

    /**
     * Calcule le coût du tronçon.
     *
     * @param poidsKg    poids du colis en kilogrammes
     * @param distanceKm distance du tronçon en kilomètres
     * @return coût en dirhams
     */
    double cout(double poidsKg, double distanceKm);
}
