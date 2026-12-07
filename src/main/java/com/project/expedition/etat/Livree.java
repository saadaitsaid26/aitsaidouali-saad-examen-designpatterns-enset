package com.project.expedition.etat;

import com.project.expedition.model.Expedition;
import com.project.expedition.model.Troncon;

/**
 * État final : aucune modification ni transition supplémentaire autorisée.
 */
public class Livree implements EtatExpedition {

    @Override
    public String getNom() {
        return "Livrée";
    }

    @Override
    public void ajouterTroncon(Expedition expedition, Troncon troncon) {
        throw new IllegalStateException("Impossible de modifier l'itinéraire : expédition déjà livrée");
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Impossible d'expédier : expédition déjà livrée");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("L'expédition est déjà livrée");
    }
}
