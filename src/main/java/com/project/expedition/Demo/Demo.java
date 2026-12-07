package com.project.expedition.Demo;

import com.project.expedition.legacy.AncienCalculateur;
import com.project.expedition.legacy.AncienCalculateurAdapter;
import com.project.expedition.model.Colis;
import com.project.expedition.model.Expedition;
import com.project.expedition.model.Site;
import com.project.expedition.model.Troncon;
import com.project.expedition.observer.ServiceInfoClient;
import com.project.expedition.observer.TableauDeBord;
import com.project.expedition.security.ContexteSecurite;
import com.project.expedition.security.Role;
import com.project.expedition.tarif.TarifExpress;
import com.project.expedition.tarif.TarifStandard;
import java.util.Locale;
import java.util.logging.ConsoleHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Démonstration console des scénarios T1 à T10 (Q4).
 */
public class Demo {

    private static final Site CASABLANCA = new Site("Casablanca", "dépôt");
    private static final Site RABAT = new Site("Rabat", "centre de tri");
    private static final Site KENITRA = new Site("Kénitra", "point relais");
    private static final Site TANGER = new Site("Tanger", "dépôt");

    public static void main(String[] args) {
        configurerJournal();
        System.out.println("=== DÉMONSTRATION EXPÉDITION (T1 à T10) ===");

        executerTestsTarifs();
        executerTestsSecurite();
        executerTestsEtats();
        executerTestsObserverEtItineraire();

        ContexteSecurite.reset();
        System.out.println("=== FIN DÉMONSTRATION ===");
    }

    private static void executerTestsTarifs() {
        System.out.println("\n--- Groupe 1 : Tarification (T1 à T3) ---");

        // T1 : Standard (90 km) + Express (45 km), 10 kg = 62,60 DH
        Expedition exp1 = creerExpeditionFigure1("EXP-T1");
        double coutT1 = exp1.estimerCout();
        afficher("T1", "Standard + Express = 62,60 DH",
                formatDh(coutT1), Math.abs(coutT1 - 62.60) < 1e-6);

        // T2 : Options suivi (+3) et manutention (+7) sur tronçon 1 = 72,60 DH
        Expedition exp2 = creerExpeditionFigure1("EXP-T2");
        Troncon t1 = exp2.getTroncons().get(0);
        t1.ajouterOption("Suivi renforcé", 3.0);
        t1.ajouterOption("Manutention spéciale", 7.0);
        double coutT2 = exp2.estimerCout();
        afficher("T2", "Options +3 et +7 sur tronçon 1 = 72,60 DH",
                formatDh(coutT2), Math.abs(coutT2 - 72.60) < 1e-6);

        // T3 : Remplacement politique tronçon 1 par AncienCalculateurAdapter
        // Stub : 200 + 3 * (10000 / 10) + 40 * 90 = 6800 centimes = 68,00 DH + 35,40 DH = 103,40 DH
        Expedition exp3 = creerExpeditionFigure1("EXP-T3");
        exp3.getTroncons().get(0).remplacerPolitique(
                new AncienCalculateurAdapter(new AncienCalculateur()));
        double coutT3 = exp3.estimerCout();
        afficher("T3", "Adapter tronçon 1 + Express tronçon 2 = 103,40 DH",
                formatDh(coutT3), Math.abs(coutT3 - 103.40) < 1e-6);
    }

    private static void executerTestsSecurite() {
        System.out.println("\n--- Groupe 2 : Sécurité AspectJ (T4 à T5) ---");

        // T4 : expedier() en CLIENT -> SecurityException, état Préparation, log EXCEPTION
        Expedition exp4 = creerExpeditionFigure1("EXP-T4");
        ContexteSecurite.setRole(Role.CLIENT);
        boolean refuseClient = false;
        String detailT4 = "";
        try {
            exp4.expedier();
        } catch (SecurityException e) {
            refuseClient = true;
            detailT4 = "EXCEPTION SecurityException (" + e.getMessage() + "), état="
                    + exp4.getEtat().getNom();
        }
        afficher("T4", "CLIENT refusé (SecurityException), état=Préparation",
                detailT4, refuseClient && "Préparation".equals(exp4.getEtat().getNom()));

        // T5 : expedier() en AGENT -> En transit, deux observateurs notifiés
        Expedition exp5 = creerExpeditionFigure1("EXP-T5");
        exp5.ajouterObservateur(new TableauDeBord());
        exp5.ajouterObservateur(new ServiceInfoClient());
        ContexteSecurite.setRole(Role.AGENT);
        exp5.expedier();
        afficher("T5", "AGENT accepté, état=En transit, 2 observateurs notifiés",
                "état=" + exp5.getEtat().getNom(),
                "En transit".equals(exp5.getEtat().getNom()));
    }

    private static void executerTestsEtats() {
        System.out.println("\n--- Groupe 3 : Machine à états (T6 à T8) ---");
        ContexteSecurite.setRole(Role.AGENT);

        // T6 : ajouterTroncon en En transit -> refus, itinéraire inchangé
        Expedition exp6 = creerExpeditionFigure1("EXP-T6");
        exp6.expedier();
        int nbAvant = exp6.getTroncons().size();
        boolean refuseAjout = false;
        String detailT6 = "";
        try {
            exp6.ajouterTroncon(new Troncon(KENITRA, TANGER, 200.0, new TarifStandard()));
        } catch (IllegalStateException e) {
            refuseAjout = true;
            detailT6 = "EXCEPTION IllegalStateException, tronçons=" + exp6.getTroncons().size();
        }
        afficher("T6", "Ajout tronçon En transit refusé, taille=2",
                detailT6, refuseAjout && exp6.getTroncons().size() == nbAvant);

        // T7 : confirmerLivraison() depuis Préparation -> refus, état inchangé
        Expedition exp7 = creerExpeditionFigure1("EXP-T7");
        boolean refuseLivraison = false;
        String detailT7 = "";
        try {
            exp7.confirmerLivraison();
        } catch (IllegalStateException e) {
            refuseLivraison = true;
            detailT7 = "EXCEPTION IllegalStateException, état=" + exp7.getEtat().getNom();
        }
        afficher("T7", "Livraison depuis Préparation refusée, état=Préparation",
                detailT7, refuseLivraison && "Préparation".equals(exp7.getEtat().getNom()));

        // T8 : confirmerLivraison() en AGENT depuis En transit -> Livrée
        Expedition exp8 = creerExpeditionFigure1("EXP-T8");
        exp8.expedier();
        exp8.confirmerLivraison();
        afficher("T8", "Confirmation AGENT depuis En transit -> Livrée",
                "état=" + exp8.getEtat().getNom(),
                "Livrée".equals(exp8.getEtat().getNom()));
    }

    private static void executerTestsObserverEtItineraire() {
        System.out.println("\n--- Groupe 4 : Observer & Itinéraire (T9 à T10) ---");
        ContexteSecurite.setRole(Role.AGENT);

        // T9 : après désabonnement, l'observateur n'est plus notifié
        Expedition exp9 = creerExpeditionFigure1("EXP-T9");
        TableauDeBord tableau = new TableauDeBord();
        ServiceInfoClient client = new ServiceInfoClient();
        final int[] compteurDesabonne = {0};
        com.project.expedition.observer.ObservateurExpedition sonde = e -> compteurDesabonne[0]++;
        exp9.ajouterObservateur(tableau);
        exp9.ajouterObservateur(client);
        exp9.ajouterObservateur(sonde);
        exp9.expedier();
        int avantSuppression = compteurDesabonne[0];
        exp9.supprimerObservateur(tableau);
        exp9.supprimerObservateur(sonde);
        exp9.confirmerLivraison();
        int apresSuppression = compteurDesabonne[0] - avantSuppression;
        afficher("T9", "Observateur désabonné non notifié après suppression",
                "avant=" + avantSuppression + ", après=" + apresSuppression,
                avantSuppression == 1 && apresSuppression == 0);

        // T10 : expédition sans tronçon et tronçon non chaîné -> refus
        Expedition expVide = new Expedition("EXP-T10-VIDE", new Colis(10.0));
        boolean refuseVide = false;
        try {
            expVide.expedier();
        } catch (IllegalStateException e) {
            refuseVide = true;
        }

        Expedition expRupture = new Expedition("EXP-T10-RUPTURE", new Colis(10.0));
        expRupture.ajouterTroncon(new Troncon(CASABLANCA, RABAT, 90.0, new TarifStandard()));
        boolean refuseRupture = false;
        try {
            expRupture.ajouterTroncon(new Troncon(TANGER, KENITRA, 45.0, new TarifExpress()));
        } catch (IllegalArgumentException e) {
            refuseRupture = true;
        }
        afficher("T10", "Itinéraire vide et rupture de chaînage refusés",
                "videRefusé=" + refuseVide + ", ruptureRefusée=" + refuseRupture,
                refuseVide && refuseRupture);
    }

    private static Expedition creerExpeditionFigure1(String reference) {
        Expedition expedition = new Expedition(reference, new Colis("COL-" + reference, 10.0));
        expedition.ajouterTroncon(new Troncon(CASABLANCA, RABAT, 90.0, new TarifStandard()));
        expedition.ajouterTroncon(new Troncon(RABAT, KENITRA, 45.0, new TarifExpress()));
        return expedition;
    }

    private static void afficher(String id, String attendu, String obtenu, boolean succes) {
        String statut = succes ? "OK" : "EXCEPTION/ECHEC";
        System.out.printf("[%s] %s | Attendu: %s | Obtenu: %s%n", id, statut, attendu, obtenu);
    }

    private static String formatDh(double montant) {
        return String.format(Locale.FRANCE, "%.2f DH", montant);
    }

    private static void configurerJournal() {
        Logger root = Logger.getLogger("com.project.expedition.journal");
        root.setUseParentHandlers(false);
        for (Handler h : root.getHandlers()) {
            root.removeHandler(h);
        }
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());
        root.addHandler(handler);
        root.setLevel(Level.ALL);
    }
}
