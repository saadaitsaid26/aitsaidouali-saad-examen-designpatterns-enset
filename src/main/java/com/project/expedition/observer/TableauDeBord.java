package com.project.expedition.observer;

import com.project.expedition.model.Expedition;

/**
 * Observateur console simulant la mise à jour d'un tableau de bord logistique.
 */
public class TableauDeBord implements ObservateurExpedition {

    @Override
    public void notifier(Expedition expedition) {
        System.out.println("[TableauDeBord] Expédition " + expedition.getReference()
                + " -> état : " + expedition.getEtat().getNom());
    }
}
