package ma.enset.logistique.model.options;

import ma.enset.logistique.model.ElementTarifaire;

import java.util.Objects;

public abstract class DecorateurOption implements ElementTarifaire {
    protected final ElementTarifaire elementDecore;

    protected DecorateurOption(ElementTarifaire elementDecore) {
        this.elementDecore = Objects.requireNonNull(elementDecore, "L'element a decorer est obligatoire");
    }

    public abstract double supplementDh();

    @Override
    public double calculerCout(double poidsKg) {
        return elementDecore.calculerCout(poidsKg) + supplementDh();
    }

    public ElementTarifaire getElementDecore() {
        return elementDecore;
    }
}
