package com.project.expedition.etat;

import com.project.expedition.model.Expedition;
import com.project.expedition.model.Troncon;

/**
 * Contrat State pour le cycle de vie d'une expédition.
 */
public interface EtatExpedition {

    String getNom();

    void ajouterTroncon(Expedition expedition, Troncon troncon);

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);
}
