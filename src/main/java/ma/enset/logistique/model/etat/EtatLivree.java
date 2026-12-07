package ma.enset.logistique.model.etat;

import ma.enset.logistique.model.Expedition;

public final class EtatLivree implements EtatExpedition {
    public static final EtatLivree INSTANCE = new EtatLivree();

    private EtatLivree() {
    }

    @Override
    public String nom() {
        return "Livree";
    }

    @Override
    public boolean peutModifierItineraire() {
        return false;
    }

    @Override
    public void expedier(Expedition expedition) {
        throw new IllegalStateException("Expedition deja livree");
    }

    @Override
    public void confirmerLivraison(Expedition expedition) {
        throw new IllegalStateException("Expedition deja livree");
    }
}
