package ma.enset.logistique.model;

import ma.enset.logistique.model.etat.EtatExpedition;
import ma.enset.logistique.model.etat.EtatPreparation;
import ma.enset.logistique.observation.ObservateurExpedition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public final class Expedition {
    private final Colis colis;
    private final List<Troncon> troncons = new ArrayList<>();
    private final Set<ObservateurExpedition> observateurs = new LinkedHashSet<>();
    private EtatExpedition etat = EtatPreparation.INSTANCE;

    public Expedition(Colis colis) {
        this.colis = Objects.requireNonNull(colis, "Le colis est obligatoire");
    }

    public void ajouterTroncon(Troncon troncon) {
        Objects.requireNonNull(troncon, "Le troncon est obligatoire");
        verifierModificationAutorisee();
        troncons.add(troncon);
    }

    public void retirerTroncon(Troncon troncon) {
        verifierModificationAutorisee();
        troncons.remove(troncon);
    }

    public void viderItineraire() {
        verifierModificationAutorisee();
        troncons.clear();
    }

    private void verifierModificationAutorisee() {
        if (!etat.peutModifierItineraire()) {
            throw new IllegalStateException(
                    "Modification de l'itineraire interdite dans l'etat " + etat.nom()
                            + " (autorisee uniquement en Preparation)");
        }
    }

    public boolean estItineraireValide() {
        if (troncons.isEmpty()) {
            return false;
        }
        for (int i = 0; i < troncons.size() - 1; i++) {
            if (!troncons.get(i).getArrivee().equals(troncons.get(i + 1).getDepart())) {
                return false;
            }
        }
        return true;
    }

    public double estimerCout() {
        if (!estItineraireValide()) {
            throw new IllegalStateException(
                    "Estimation impossible : itineraire vide ou discontinuity entre troncons");
        }
        double total = 0;
        for (Troncon troncon : troncons) {
            total += troncon.calculerCout(colis);
        }
        return total;
    }

    public void expedier() {
        etat.expedier(this);
    }

    public void confirmerLivraison() {
        etat.confirmerLivraison(this);
    }

    public void changerEtat(EtatExpedition nouvelEtat) {
        EtatExpedition ancienEtat = this.etat;
        this.etat = Objects.requireNonNull(nouvelEtat, "Le nouvel etat est obligatoire");
        for (ObservateurExpedition observateur : observateurs) {
            observateur.onChangementEtat(this, ancienEtat, nouvelEtat);
        }
    }

    public void ajouterObservateur(ObservateurExpedition observateur) {
        if (observateur != null) {
            observateurs.add(observateur);
        }
    }

    public void retirerObservateur(ObservateurExpedition observateur) {
        observateurs.remove(observateur);
    }

    public Colis getColis() {
        return colis;
    }

    public EtatExpedition getEtat() {
        return etat;
    }

    public String getNomEtat() {
        return etat.nom();
    }

    public List<Troncon> getTroncons() {
        return Collections.unmodifiableList(troncons);
    }

    @Override
    public String toString() {
        return "Expedition " + colis.getReference() + " [" + etat.nom() + ", "
                + troncons.size() + " troncon(s)]";
    }
}
