package com.project.expedition.legacy;

/**
 * Ancien calculateur conservé tel quel par l'adaptateur.
 *
 * <p>Stub à formule factice, explicitement documentée :
 * {@code centimes = 200 + 3 × (poidsGrammes / 10) + 40 × distanceKm}.
 * Cette formule n'est pas représentative d'un tarif réel ; elle sert uniquement
 * à vérifier la conversion grammes/centimes de l'adaptateur et ne doit pas être
 * modifiée.</p>
 */
public class AncienCalculateur {

    /**
     * Calcule un prix en centimes.
     *
     * @param poidsGrammes poids en grammes
     * @param distanceKm   distance en kilomètres
     * @return prix en centimes
     */
    public long prixCentimes(int poidsGrammes, double distanceKm) {
        if (poidsGrammes <= 0) {
            throw new IllegalArgumentException("Le poids doit être strictement positif");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        return Math.round(200.0 + 3.0 * poidsGrammes / 10.0 + 40.0 * distanceKm);
    }
}
