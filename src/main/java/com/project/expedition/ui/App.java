package com.project.expedition.ui;

import com.project.expedition.legacy.AncienCalculateur;
import com.project.expedition.legacy.AncienCalculateurAdapter;
import com.project.expedition.model.Colis;
import com.project.expedition.model.Expedition;
import com.project.expedition.model.Site;
import com.project.expedition.model.Troncon;
import com.project.expedition.observer.ObservateurExpedition;
import com.project.expedition.security.ContexteSecurite;
import com.project.expedition.security.Role;
import com.project.expedition.tarif.OptionTarifaire;
import com.project.expedition.tarif.PolitiqueTarifaire;
import com.project.expedition.tarif.TarifExpress;
import com.project.expedition.tarif.TarifStandard;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Interface graphique JavaFX (Java pur, sans FXML) pour la gestion des expéditions (Q6).
 */
public class App extends Application {

    private static final Site CASABLANCA = new Site("Casablanca", "dépôt");
    private static final Site RABAT = new Site("Rabat", "centre de tri");
    private static final Site KENITRA = new Site("Kénitra", "point relais");

    private Expedition expedition;
    private int compteurExpedition = 1;

    private final ChoiceBox<Role> roleChoice = new ChoiceBox<>(
            FXCollections.observableArrayList(Role.AGENT, Role.CLIENT));
    private final TextField poidsField = new TextField("10");
    private final ComboBox<Site> departCombo = new ComboBox<>(
            FXCollections.observableArrayList(CASABLANCA, RABAT, KENITRA));
    private final ComboBox<Site> arriveeCombo = new ComboBox<>(
            FXCollections.observableArrayList(CASABLANCA, RABAT, KENITRA));
    private final TextField distanceField = new TextField("90");
    private final ComboBox<String> politiqueCombo = new ComboBox<>(
            FXCollections.observableArrayList("Standard", "Express", "Ancien"));
    private final CheckBox suiviCheck = new CheckBox("Suivi renforcé (+3 DH)");
    private final CheckBox manutentionCheck = new CheckBox("Manutention spéciale (+7 DH)");

    private final ObservableList<Troncon> tronconsData = FXCollections.observableArrayList();
    private final TableView<Troncon> tableTroncons = new TableView<>(tronconsData);
    private final Label etatLabel = new Label();
    private final Label coutLabel = new Label();
    private final TextArea notificationsArea = new TextArea();

    private final ObservateurExpedition observateurUi = exp -> notificationsArea.appendText(
            "[Notification] Expédition " + exp.getReference()
                    + " -> nouvel état : " + exp.getEtat().getNom()
                    + " (coût estimé : " + formaterCoutCourant(exp) + ")\n");

    @Override
    public void start(Stage stage) {
        initialiserControles();
        creerNouvelleExpedition(10.0);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setTop(construireBarreSuperieure());
        root.setCenter(construireCentre());
        root.setBottom(construireBas());

        Scene scene = new Scene(root, 920, 620);
        stage.setTitle("Gestion des expéditions — ENSET");
        stage.setScene(scene);
        stage.show();
    }

    private void initialiserControles() {
        roleChoice.setValue(Role.CLIENT);
        ContexteSecurite.setRole(Role.CLIENT);
        roleChoice.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau != null) {
                ContexteSecurite.setRole(nouveau);
            }
        });

        departCombo.setValue(CASABLANCA);
        arriveeCombo.setValue(RABAT);
        politiqueCombo.setValue("Standard");

        notificationsArea.setEditable(false);
        notificationsArea.setPrefRowCount(5);
        configurerTable();
    }

    private VBox construireBarreSuperieure() {
        Button nouvelleBtn = new Button("Nouvelle expédition");
        nouvelleBtn.setOnAction(e -> reinitialiserExpedition());

        HBox ligneHaut = new HBox(10,
                new Label("Rôle actif :"), roleChoice,
                new Label("Poids colis (kg) :"), poidsField,
                nouvelleBtn);
        ligneHaut.setPadding(new Insets(0, 0, 10, 0));

        GridPane formulaire = new GridPane();
        formulaire.setHgap(10);
        formulaire.setVgap(8);

        Button ajouterBtn = new Button("Ajouter tronçon");
        ajouterBtn.setOnAction(e -> ajouterTroncon());

        formulaire.add(new Label("Départ :"), 0, 0);
        formulaire.add(departCombo, 1, 0);
        formulaire.add(new Label("Arrivée :"), 2, 0);
        formulaire.add(arriveeCombo, 3, 0);
        formulaire.add(new Label("Distance (km) :"), 4, 0);
        formulaire.add(distanceField, 5, 0);

        HBox optionsBox = new HBox(12, suiviCheck, manutentionCheck, ajouterBtn);
        formulaire.add(new Label("Politique :"), 0, 1);
        formulaire.add(politiqueCombo, 1, 1);
        formulaire.add(optionsBox, 2, 1, 4, 1);

        VBox top = new VBox(8, ligneHaut, formulaire);
        top.setPadding(new Insets(0, 0, 10, 0));
        return top;
    }

    private VBox construireCentre() {
        VBox.setVgrow(tableTroncons, Priority.ALWAYS);
        return new VBox(6, new Label("Itinéraire et coûts des tronçons :"), tableTroncons);
    }

    private VBox construireBas() {
        Button expedierBtn = new Button("Expédier");
        expedierBtn.setOnAction(e -> executerTransition(() -> expedition.expedier()));

        Button confirmerBtn = new Button("Confirmer livraison");
        confirmerBtn.setOnAction(e -> executerTransition(() -> expedition.confirmerLivraison()));

        HBox barreActions = new HBox(16,
                new Label("État :"), etatLabel,
                new Label("Coût estimé :"), coutLabel,
                expedierBtn, confirmerBtn);
        barreActions.setPadding(new Insets(10, 0, 8, 0));

        return new VBox(6, barreActions, new Label("Journal des notifications (Observer) :"),
                notificationsArea);
    }

    private void configurerTable() {
        TableColumn<Troncon, String> colDepart = new TableColumn<>("Départ");
        colDepart.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDepart().toString()));
        colDepart.setPrefWidth(190);

        TableColumn<Troncon, String> colArrivee = new TableColumn<>("Arrivée");
        colArrivee.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getArrivee().toString()));
        colArrivee.setPrefWidth(190);

        TableColumn<Troncon, String> colDistance = new TableColumn<>("Distance");
        colDistance.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.FRANCE, "%.1f km", c.getValue().getDistanceKm())));
        colDistance.setPrefWidth(100);

        TableColumn<Troncon, String> colPolitique = new TableColumn<>("Politique & options");
        colPolitique.setCellValueFactory(c -> new SimpleStringProperty(
                decrirePolitique(c.getValue().getPolitique())));
        colPolitique.setPrefWidth(280);

        TableColumn<Troncon, String> colCout = new TableColumn<>("Coût");
        colCout.setCellValueFactory(c -> new SimpleStringProperty(
                String.format(Locale.FRANCE, "%.2f DH",
                        c.getValue().cout(expedition.getColis().getPoidsKg()))));
        colCout.setPrefWidth(110);

        tableTroncons.getColumns().setAll(
                List.of(colDepart, colArrivee, colDistance, colPolitique, colCout));
    }

    private void reinitialiserExpedition() {
        try {
            double poids = Double.parseDouble(poidsField.getText().trim().replace(',', '.'));
            compteurExpedition++;
            creerNouvelleExpedition(poids);
            notificationsArea.clear();
            departCombo.setValue(CASABLANCA);
            arriveeCombo.setValue(RABAT);
        } catch (RuntimeException ex) {
            afficherErreur("Création d'expédition refusée", ex);
        }
    }

    private void creerNouvelleExpedition(double poidsKg) {
        expedition = new Expedition("EXP-UI-" + compteurExpedition, new Colis(poidsKg));
        expedition.ajouterObservateur(observateurUi);
        rafraichirVue();
    }

    private void ajouterTroncon() {
        try {
            double distance = Double.parseDouble(distanceField.getText().trim().replace(',', '.'));
            PolitiqueTarifaire politique = creerPolitiqueSelectionnee();
            Troncon troncon = new Troncon(
                    departCombo.getValue(), arriveeCombo.getValue(), distance, politique);
            if (suiviCheck.isSelected()) {
                troncon.ajouterOption("Suivi renforcé", 3.0);
            }
            if (manutentionCheck.isSelected()) {
                troncon.ajouterOption("Manutention spéciale", 7.0);
            }
            expedition.ajouterTroncon(troncon);
            departCombo.setValue(troncon.getArrivee());
            if (RABAT.equals(troncon.getArrivee())) {
                arriveeCombo.setValue(KENITRA);
            }
            rafraichirVue();
        } catch (RuntimeException ex) {
            afficherErreur("Ajout de tronçon refusé", ex);
        }
    }

    private void executerTransition(Runnable action) {
        try {
            ContexteSecurite.setRole(roleChoice.getValue());
            action.run();
        } catch (RuntimeException ex) {
            afficherErreur("Opération refusée", ex);
        } finally {
            rafraichirVue();
        }
    }

    private PolitiqueTarifaire creerPolitiqueSelectionnee() {
        String choix = politiqueCombo.getValue();
        if ("Express".equals(choix)) {
            return new TarifExpress();
        }
        if ("Ancien".equals(choix)) {
            return new AncienCalculateurAdapter(new AncienCalculateur());
        }
        return new TarifStandard();
    }

    private void rafraichirVue() {
        tronconsData.setAll(expedition.getTroncons());
        tableTroncons.refresh();
        etatLabel.setText(expedition.getEtat().getNom());
        coutLabel.setText(formaterCoutCourant(expedition));
    }

    private static String formaterCoutCourant(Expedition exp) {
        if (exp.getTroncons().isEmpty()) {
            return "0,00 DH";
        }
        return String.format(Locale.FRANCE, "%.2f DH", exp.estimerCout());
    }

    private static String decrirePolitique(PolitiqueTarifaire politique) {
        List<String> options = new ArrayList<>();
        PolitiqueTarifaire courante = politique;
        while (courante instanceof OptionTarifaire option) {
            options.add(option.getLibelle() + " (+"
                    + String.format(Locale.FRANCE, "%.0f", option.getMontant()) + " DH)");
            courante = option.getDelegue();
        }
        Collections.reverse(options);
        String base;
        if (courante instanceof TarifStandard) {
            base = "Standard";
        } else if (courante instanceof TarifExpress) {
            base = "Express";
        } else if (courante instanceof AncienCalculateurAdapter) {
            base = "Ancien calculateur";
        } else {
            base = courante.getClass().getSimpleName();
        }
        return options.isEmpty() ? base : base + " + " + String.join(", ", options);
    }

    private static void afficherErreur(String titre, Throwable ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setHeaderText(ex.getClass().getSimpleName());
        alert.setContentText(ex.getMessage());
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
