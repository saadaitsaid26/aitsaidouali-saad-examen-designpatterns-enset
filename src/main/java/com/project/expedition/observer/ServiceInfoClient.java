package com.project.expedition.observer;

import com.project.expedition.model.Expedition;

/**
 * Observateur console simulant l'envoi d'une notification au client.
 */
public class ServiceInfoClient implements ObservateurExpedition {

    @Override
    public void notifier(Expedition expedition) {
        System.out.println("[ServiceInfoClient] Notification client pour " + expedition.getReference()
                + " : nouvel état = " + expedition.getEtat().getNom());
    }
}
