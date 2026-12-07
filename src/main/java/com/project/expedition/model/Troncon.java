package com.project.expedition.model;

import com.project.expedition.tarif.OptionTarifaire;
import com.project.expedition.tarif.PolitiqueTarifaire;

/**
 * Portion d'itinéraire reliant deux sites et portant une politique tarifaire remplaçable.
 * Les options tarifaires sont des décorateurs cumulés sur cette politique.
 */
public class Troncon {

    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politique;

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politique) {
        if (depart == null || arrivee == null) {
            throw new IllegalArgumentException("Les sites de départ et d'arrivée sont obligatoires");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("La distance doit être strictement positive");
        }
        if (politique == null) {
            throw new IllegalArgumentException("La politique tarifaire est obligatoire");
        }
        this.depart = depart;
        this.arrivee = arrivee;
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

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public PolitiqueTarifaire getPolitique() {
        return politique;
    }
}
