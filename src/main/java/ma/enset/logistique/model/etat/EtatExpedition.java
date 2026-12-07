package ma.enset.logistique.model.etat;

import ma.enset.logistique.model.Expedition;

public interface EtatExpedition {
    String nom();

    boolean peutModifierItineraire();

    void expedier(Expedition expedition);

    void confirmerLivraison(Expedition expedition);
}
