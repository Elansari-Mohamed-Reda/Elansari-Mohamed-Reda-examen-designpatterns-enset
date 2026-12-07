package ma.enset.logistique.model.options;

import ma.enset.logistique.model.ElementTarifaire;

public final class SuiviRenforce extends DecorateurOption {
    public static final double PRIX_DH = 3.0;

    public SuiviRenforce(ElementTarifaire elementDecore) {
        super(elementDecore);
    }

    @Override
    public double supplementDh() {
        return PRIX_DH;
    }
}
