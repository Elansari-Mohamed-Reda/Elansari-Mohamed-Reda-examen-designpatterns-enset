package ma.enset.logistique.tarification;

public class AncienCalculateurTarifaire {
    public int prixCentimes(int poidsGrammes, double distanceKm) {
        double prixDh = 3.00 + 0.05 * distanceKm + 1.20 * (poidsGrammes / 1000.0);
        return (int) Math.round(prixDh * 100);
    }
}
