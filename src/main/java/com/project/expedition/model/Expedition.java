package com.project.expedition.model;

import com.project.expedition.etat.EtatExpedition;
import com.project.expedition.etat.Preparation;
import com.project.expedition.observer.ObservateurExpedition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Expédition d'un colis sur un itinéraire ordonné de tronçons chaînés.
 * Délègue son cycle de vie à son état courant (pattern State).
 */
public class Expedition {

    private final String reference;
    private final Colis colis;
    private final List<Troncon> troncons = new ArrayList<>();
    private final List<ObservateurExpedition> observateurs = new ArrayList<>();
    private EtatExpedition etat;

    public Expedition(Colis colis) {
        this("EXP-1", colis);
    }

    public Expedition(String reference, Colis colis) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La référence de l'expédition est obligatoire");
        }
        if (colis == null) {
            throw new IllegalArgumentException("Le colis est obligatoire");
        }
        this.reference = reference.trim();
        this.colis = colis;
        this.etat = new Preparation();
    }

    public void ajouterTroncon(Troncon troncon) {
        etat.ajouterTroncon(this, troncon);
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    /**
     * Additionne les coûts des tronçons (et options) dès que l'itinéraire est valide.
     */
    public double estimerCout() {
        verifierItineraireValide();
        double total = 0.0;
        for (Troncon troncon : troncons) {
            total += troncon.cout(colis.getPoidsKg());
        }
        return total;
    }

    public void verifierItineraireValide() {
        if (troncons.isEmpty()) {
            throw new IllegalStateException("L'itinéraire doit contenir au moins un tronçon");
        }
        for (int i = 1; i < troncons.size(); i++) {
            Site arriveePrecedente = troncons.get(i - 1).getArrivee();
            Site departCourant = troncons.get(i).getDepart();
            if (!arriveePrecedente.equals(departCourant)) {
                throw new IllegalStateException("Rupture de chaînage dans l'itinéraire");
            }
        }
    }

    public void enregistrerTroncon(Troncon troncon) {
        if (troncon == null) {
            throw new IllegalArgumentException("Le tronçon est obligatoire");
        }
        if (!troncons.isEmpty()) {
            Site arriveePrecedente = troncons.get(troncons.size() - 1).getArrivee();
            if (!arriveePrecedente.equals(troncon.getDepart())) {
                throw new IllegalArgumentException(
                        "Rupture de chaînage : le départ doit correspondre à l'arrivée précédente");
            }
        }
        troncons.add(troncon);
    }

    public void changerEtat(EtatExpedition nouvelEtat) {
        if (nouvelEtat == null) {
            throw new IllegalArgumentException("Le nouvel état est obligatoire");
        }
        this.etat = nouvelEtat;
        notifierObservateurs();
    }

    public void ajouterObservateur(ObservateurExpedition observateur) {
        if (observateur == null) {
            throw new IllegalArgumentException("L'observateur est obligatoire");
        }
        if (!observateurs.contains(observateur)) {
            observateurs.add(observateur);
        }
    }

    public void supprimerObservateur(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    private void notifierObservateurs() {
        for (ObservateurExpedition observateur : new ArrayList<>(observateurs)) {
            observateur.notifier(this);
        }
    }

    public String getReference() {
        return reference;
    }

    public Colis getColis() {
        return colis;
    }

    public List<Troncon> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }

    public EtatExpedition getEtat() {
        return etat;
    }
}
