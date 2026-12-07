package com.project.expedition.model;

import com.project.expedition.tarif.OptionTarifaire;
import com.project.expedition.tarif.PolitiqueTarifaire;

/**
 * Portion d'itinéraire portant une politique tarifaire remplaçable.
 * Les options tarifaires sont des décorateurs cumulés sur cette politique.
 */
public class Troncon {

    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public Troncon(double distanceKm, PolitiqueTarifaire politique) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        if (politique == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.distanceKm = distanceKm;
        this.politique = politique;
    }

    /**
     * Calcule le coût du tronçon pour un poids donné.
     */
    public double cout(double poidsKg) {
        return politique.cout(poidsKg, distanceKm);
    }

    /**
     * Ajoute une option cumulable en enveloppant la politique courante.
     */
    public void ajouterOption(String libelle, double montant) {
        politique = new OptionTarifaire(politique, libelle, montant);
    }

    /**
     * Remplace la politique courante, y compris les options déjà cumulées.
     */
    public void remplacerPolitique(PolitiqueTarifaire nouvelle) {
        if (nouvelle == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.politique = nouvelle;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }
}
