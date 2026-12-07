package ma.enset.logistique.observation;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.etat.EtatExpedition;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class TableauDeBord implements ObservateurExpedition {
    private final List<String> evenements = new ArrayList<>();

    @Override
    public void onChangementEtat(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat) {
        evenements.add(expedition.getColis().getReference() + " : "
                + ancienEtat.nom() + " -> " + nouvelEtat.nom());
    }

    public List<String> getEvenements() {
        return Collections.unmodifiableList(evenements);
    }

    public String getDernierEvenement() {
        return evenements.isEmpty() ? null : evenements.get(evenements.size() - 1);
    }

    public int getNombreEvenements() {
        return evenements.size();
    }
}
