package ma.enset.logistique.model.etat;

import ma.enset.logistique.model.Expedition;

public final class EtatPreparation implements EtatExpedition {
    public static final EtatPreparation INSTANCE = new EtatPreparation();

    private EtatPreparation() {
    }

    @Override
    public String nom() {
        return "Preparation";
    }

    @Override
    public boolean peutModifierItineraire() {
        return true;
    }

    @Override
    public void expedier(Expedition expedition) {
        if (!expedition.estItineraireValide()) {
            throw new IllegalStateException(
                    "Expedition refusee : itineraire invalide ou vide pour le colis "
                            + expedition.getColis().getReference());
        }
        expedition.changerEtat(EtatEnTransit.INSTANCE);
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException(
                "Livraison impossible depuis l'etat Preparation : l'expedition n'est pas encore en transit");
    }
}
