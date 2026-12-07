package ma.enset.logistique.model;

import java.util.Objects;

public final class Colis {
    private final String reference;
    private final double poidsKg;

    public Colis(String reference, double poidsKg) {
        if (reference == null || reference.isBlank()) {
            throw new IllegalArgumentException("La reference du colis ne doit pas etre vide");
        }
        if (!Double.isFinite(poidsKg) || poidsKg <= 0) {
            throw new IllegalArgumentException("Le poids du colis doit etre strictement positif (kg) : " + poidsKg);
        }
        this.reference = reference.trim();
        this.poidsKg = poidsKg;
    }

    public String getReference() {
        return reference;
    }

    public double getPoidsKg() {
        return poidsKg;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Colis colis)) {
            return false;
        }
        return reference.equals(colis.reference);
    }

    @Override
    public int hashCode() {
        return Objects.hash(reference);
    }

    @Override
    public String toString() {
        return "Colis " + reference + " (" + poidsKg + " kg)";
    }
}
