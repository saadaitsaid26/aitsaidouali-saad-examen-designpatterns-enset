package com.project.expedition.observer;

import com.project.expedition.model.Expedition;

/**
 * Observateur notifié après chaque transition d'état réussie d'une expédition.
 */
public interface ObservateurExpedition {

    void notifier(Expedition expedition);
}
