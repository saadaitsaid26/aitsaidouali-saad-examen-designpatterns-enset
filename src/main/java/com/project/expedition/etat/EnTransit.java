package com.project.expedition.etat;

import com.project.expedition.model.Expedition;
import com.project.expedition.model.Troncon;

/**
 * État en transit : interdit la modification d'itinéraire et autorise la confirmation de livraison.
 */
public class EnTransit implements EtatExpedition {

    @Override
    public String getNom() {
        return "En transit";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw new IllegalStateException("Impossible de modifier l'itinéraire en état En transit");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("L'expédition est déjà en transit");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(new Livree());
    }
}
