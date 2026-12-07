package ma.enset.logistique.model;

import ma.enset.logistique.model.options.ManutentionSpeciale;
import ma.enset.logistique.model.options.SuiviRenforce;
import ma.enset.logistique.tarification.PolitiqueStandard;
import ma.enset.logistique.tarification.PolitiqueTarifaire;

import java.util.Objects;

public final class Troncon implements ElementTarifaire {
    private final Site depart;
    private final Site arrivee;
    private final double distanceKm;
    private PolitiqueTarifaire politiqueTarifaire;

    private ElementTarifaire elementCourant;

    public Troncon(Site depart, Site arrivee, double distanceKm) {
        this(depart, arrivee, distanceKm, new PolitiqueStandard());
    }

    public Troncon(Site depart, Site arrivee, double distanceKm, PolitiqueTarifaire politiqueTarifaire) {
        this.depart = Objects.requireNonNull(depart, "Le site de depart est obligatoire");
        this.arrivee = Objects.requireNonNull(arrivee, "Le site d'arrivee est obligatoire");
        if (depart.equals(arrivee)) {
            throw new IllegalArgumentException("Un troncon ne peut pas relier un site a lui-meme : " + depart);
        }
        if (!Double.isFinite(distanceKm) || distanceKm <= 0) {
            throw new IllegalArgumentException("La distance du troncon doit etre strictement positive (km) : " + distanceKm);
        }
        this.distanceKm = distanceKm;
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire, "La politique tarifaire est obligatoire");
        this.elementCourant = poidsKg -> this.politiqueTarifaire.calculer(poidsKg, this.distanceKm);
    }

    public void setPolitiqueTarifaire(PolitiqueTarifaire politiqueTarifaire) {
        this.politiqueTarifaire = Objects.requireNonNull(politiqueTarifaire, "La politique tarifaire est obligatoire");
    }

    public PolitiqueTarifaire getPolitiqueTarifaire() {
        return politiqueTarifaire;
    }

    public void ajouterSuiviRenforce() {
        elementCourant = new SuiviRenforce(elementCourant);
    }

    public void ajouterManutentionSpeciale() {
        elementCourant = new ManutentionSpeciale(elementCourant);
    }

    @Override
    public double calculerCout(double poidsKg) {
        return elementCourant.calculerCout(poidsKg);
    }

    public double calculerCout(Colis colis) {
        Objects.requireNonNull(colis, "Le colis est obligatoire");
        return calculerCout(colis.getPoidsKg());
    }

    public Site getDepart() {
        return depart;
    }

    public Site getArrivee() {
        return arrivee;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    @Override
    public String toString() {
        return depart.getCode() + " -> " + arrivee.getCode()
                + " (" + distanceKm + " km, " + politiqueTarifaire.nom() + ")";
    }
}
