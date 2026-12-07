package com.project.expedition.etat;

import com.project.expedition.model.Expedition;
import com.project.expedition.model.Troncon;

/**
 * État initial : autorise la construction de l'itinéraire et le passage en transit.
 */
public class Preparation implements EtatExpedition {

    @Override
    public String getNom() {
        return "Préparation";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        expedition.enregistrerTroncon(troncon);
    }

    @Override
    public void expedier(Expedition expedition) {
        expedition.verifierItineraireValide();
        expedition.changerEtat(new EnTransit());
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Impossible de confirmer la livraison depuis l'état Préparation");
    }
}
