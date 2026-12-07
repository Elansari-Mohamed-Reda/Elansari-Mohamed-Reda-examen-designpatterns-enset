package ma.enset.logistique.ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.SiteType;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observation.TableauDeBord;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Role;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarification.PolitiqueExpress;
import ma.enset.logistique.tarification.PolitiqueStandard;

import java.util.List;

public final class ExpeditionApplication extends Application {
    private Expedition expedition;
    private final TableauDeBord tableauDeBord = new TableauDeBord();

    private final TextField referenceField = new TextField("COL-2026-001");
    private final TextField poidsField = new TextField("10");
    private final TextField distanceField = new TextField("90");
    private final ComboBox<Site> departCombo = new ComboBox<>();
    private final ComboBox<Site> arriveeCombo = new ComboBox<>();
    private final ComboBox<String> politiqueCombo = new ComboBox<>(FXCollections.observableArrayList("Standard", "Express"));
    private final ComboBox<Role> roleCombo = new ComboBox<>(FXCollections.observableArrayList(Role.values()));
    private final CheckBox suiviCheck = new CheckBox("Suivi renforce (+3 DH)");
    private final CheckBox manutentionCheck = new CheckBox("Manutention speciale (+7 DH)");
    private final ListView<Troncon> tronconsView = new ListView<>();
    private final Label statutLabel = new Label("Aucune expedition creee");
    private final Label coutLabel = new Label("Cout estime : -");
    private final TextArea journalLabel = new TextArea();
    private final Label messageLabel = new Label();

    private List<Site> sites() {
        return List.of(
                new Site("CASA", "Casablanca", SiteType.DEPOT),
                new Site("RABAT", "Rabat", SiteType.CENTRE_TRI),
                new Site("KENITRA", "Kenitra", SiteType.POINT_RELAIS),
                new Site("AGADIR", "Agadir", SiteType.DEPOT));
    }

    @Override
    public void start(Stage stage) {
        departCombo.getItems().addAll(sites());
        arriveeCombo.getItems().addAll(sites());
        departCombo.setValue(departCombo.getItems().get(0));
        arriveeCombo.setValue(arriveeCombo.getItems().get(1));
        politiqueCombo.setValue("Standard");
        roleCombo.setValue(Role.AGENT);
        journalLabel.setEditable(false);
        journalLabel.setPrefRowCount(6);

        GridPane formulaire = new GridPane();
        formulaire.setHgap(8);
        formulaire.setVgap(8);
        formulaire.setPadding(new Insets(10));
        formulaire.add(new Label("Reference colis"), 0, 0);
        formulaire.add(referenceField, 1, 0);
        formulaire.add(new Label("Poids (kg)"), 0, 1);
        formulaire.add(poidsField, 1, 1);
        formulaire.add(new Label("Site de depart"), 0, 2);
        formulaire.add(departCombo, 1, 2);
        formulaire.add(new Label("Site d'arrivee"), 0, 3);
        formulaire.add(arriveeCombo, 1, 3);
        formulaire.add(new Label("Distance (km)"), 0, 4);
        formulaire.add(distanceField, 1, 4);
        formulaire.add(new Label("Politique tarifaire"), 0, 5);
        formulaire.add(politiqueCombo, 1, 5);
        formulaire.add(suiviCheck, 1, 6);
        formulaire.add(manutentionCheck, 1, 7);
        formulaire.add(new Label("Role connecte (AOP)"), 0, 8);
        formulaire.add(roleCombo, 1, 8);

        Button creerButton = new Button("Creer l'expedition");
        creerButton.setOnAction(e -> creerExpedition());
        Button ajouterButton = new Button("Ajouter le troncon");
        ajouterButton.setOnAction(e -> ajouterTroncon());
        Button estimerButton = new Button("Estimer le cout");
        estimerButton.setOnAction(e -> estimerCout());
        Button expedierButton = new Button("Expedier (AGENT)");
        expedierButton.setOnAction(e -> expedier());
        Button livrerButton = new Button("Confirmer la livraison (AGENT)");
        livrerButton.setOnAction(e -> confirmerLivraison());

        VBox actions = new VBox(8, creerButton, ajouterButton, estimerButton, expedierButton, livrerButton);
        actions.setPadding(new Insets(10));

        VBox bas = new VBox(6, statutLabel, coutLabel, new Label("Itineraire"), tronconsView,
                new Label("Journal (tableau de bord)"), journalLabel, messageLabel);
        bas.setPadding(new Insets(10));

        BorderPane racine = new BorderPane();
        racine.setTop(formulaire);
        racine.setLeft(actions);
        racine.setCenter(bas);

        stage.setTitle("Expeditions logistiques - ENSET");
        stage.setScene(new Scene(racine, 720, 620));
        stage.show();
    }

    private void appliquerRole() {
        Role role = roleCombo.getValue() == null ? Role.VISITEUR : roleCombo.getValue();
        ContexteSecurite.definirUtilisateur(new Utilisateur("utilisateur-ui", role));
    }

    private void rafraichir() {
        if (expedition == null) {
            return;
        }
        tronconsView.setItems(FXCollections.observableArrayList(expedition.getTroncons()));
        statutLabel.setText("Expedition " + expedition.getColis().getReference()
                + " - Etat : " + expedition.getNomEtat());
        journalLabel.setText(String.join("\n", tableauDeBord.getEvenements()));
    }

    private void erreur(String message) {
        messageLabel.setText(message);
    }

    private void creerExpedition() {
        try {
            double poids = Double.parseDouble(poidsField.getText().trim().replace(',', '.'));
            expedition = new Expedition(new Colis(referenceField.getText(), poids));
            expedition.ajouterObservateur(tableauDeBord);
            messageLabel.setText("Expedition creee en etat Preparation");
            rafraichir();
        } catch (RuntimeException exception) {
            erreur("Erreur : " + exception.getMessage());
        }
    }

    private void ajouterTroncon() {
        if (expedition == null) {
            erreur("Creez d'abord l'expedition");
            return;
        }
        try {
            double distance = Double.parseDouble(distanceField.getText().trim().replace(',', '.'));
            Troncon troncon = new Troncon(departCombo.getValue(), arriveeCombo.getValue(), distance);
            if ("Express".equals(politiqueCombo.getValue())) {
                troncon.setPolitiqueTarifaire(new PolitiqueExpress());
            } else {
                troncon.setPolitiqueTarifaire(new PolitiqueStandard());
            }
            if (suiviCheck.isSelected()) {
                troncon.ajouterSuiviRenforce();
            }
            if (manutentionCheck.isSelected()) {
                troncon.ajouterManutentionSpeciale();
            }
            expedition.ajouterTroncon(troncon);
            messageLabel.setText(expedition.estItineraireValide()
                    ? "Troncon ajoute, itineraire valide" : "Attention : itineraire invalide (continuite rompure)");
            rafraichir();
        } catch (RuntimeException exception) {
            erreur("Erreur : " + exception.getMessage());
        }
    }

    private void estimerCout() {
        if (expedition == null) {
            erreur("Creez d'abord l'expedition");
            return;
        }
        try {
            coutLabel.setText(String.format("Cout estime : %.2f DH", expedition.estimerCout()));
            messageLabel.setText("");
        } catch (RuntimeException exception) {
            erreur("Erreur : " + exception.getMessage());
        }
    }

    private void expedier() {
        if (expedition == null) {
            erreur("Creez d'abord l'expedition");
            return;
        }
        appliquerRole();
        try {
            expedition.expedier();
            messageLabel.setText("Expedition en transit");
        } catch (RuntimeException exception) {
            erreur("Refus : " + exception.getMessage());
        } finally {
            rafraichir();
        }
    }

    private void confirmerLivraison() {
        if (expedition == null) {
            erreur("Creez d'abord l'expedition");
            return;
        }
        appliquerRole();
        try {
            expedition.confirmerLivraison();
            messageLabel.setText("Livraison confirmee");
        } catch (RuntimeException exception) {
            erreur("Refus : " + exception.getMessage());
        } finally {
            rafraichir();
        }
    }
}
