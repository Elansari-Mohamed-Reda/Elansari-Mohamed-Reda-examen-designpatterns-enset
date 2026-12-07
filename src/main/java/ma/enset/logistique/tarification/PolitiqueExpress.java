package ma.enset.logistique.tarification;

public final class PolitiqueExpress implements PolitiqueTarifaire {
    @Override
    public double calculer(double poidsKg, double distanceKm) {
        return 10 + 0.12 * distanceKm + 2 * poidsKg;
    }

    @Override
    public String nom() {
        return "Express";
    }
}
