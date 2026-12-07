package ma.enset.logistique.model.options;

import ma.enset.logistique.model.ElementTarifaire;

public final class ManutentionSpeciale extends DecorateurOption {
    public static final double PRIX_DH = 7.0;

    public ManutentionSpeciale(ElementTarifaire elementDecore) {
        super(elementDecore);
    }

    @Override
    public double supplementDh() {
        return PRIX_DH;
    }
}
