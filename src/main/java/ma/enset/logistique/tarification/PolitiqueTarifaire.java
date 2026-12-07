package ma.enset.logistique.tarification;

public interface PolitiqueTarifaire {
    double calculer(double poidsKg, double distanceKm);

    default String nom() {
        return getClass().getSimpleName();
    }
}
