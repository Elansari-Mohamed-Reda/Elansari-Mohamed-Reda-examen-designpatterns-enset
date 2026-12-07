package ma.enset.logistique.observation;

import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.etat.EtatExpedition;

public interface ObservateurExpedition {
    void onChangementEtat(Expedition expedition, EtatExpedition ancienEtat, EtatExpedition nouvelEtat);
}
