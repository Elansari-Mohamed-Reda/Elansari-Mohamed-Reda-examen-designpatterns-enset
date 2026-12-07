package ma.enset.logistique.tarification;

public final class AdaptateurAncienCalculateur implements PolitiqueTarifaire {
    private final AncienCalculateurTarifaire ancien;

    public AdaptateurAncienCalculateur(AncienCalculateurTarifaire ancien) {
        if (ancien == null) {
            throw new IllegalArgumentException("L'ancien calculateur est obligatoire");
        }
        this.ancien = ancien;
    }

    public AdaptateurAncienCalculateur() {
        this(new AncienCalculateurTarifaire());
    }

    @Override
    public double calculer(double poidsKg, double distanceKm) {
        int poidsGrammes = (int) Math.round(poidsKg * 1000);
        int centimes = ancien.prixCentimes(poidsGrammes, distanceKm);
        return centimes / 100.0;
    }

    @Override
    public String nom() {
        return "Ancien calculateur (adapte)";
    }
}
