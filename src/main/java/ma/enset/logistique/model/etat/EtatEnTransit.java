package ma.enset.logistique.model.etat;

import ma.enset.logistique.model.Expedition;

public final class EtatEnTransit implements EtatExpedition {
    public static final EtatEnTransit INSTANCE = new EtatEnTransit();

    private EtatEnTransit() {
    }

    @Override
    public String nom() {
        return "En transit";
    }

    @Override
    public boolean peutModifierItineraire() {
        return false;
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Expedition deja en transit");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        expedition.changerEtat(EtatLivree.INSTANCE);
    }
}
