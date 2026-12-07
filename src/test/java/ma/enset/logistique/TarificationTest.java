package ma.enset.logistique;

import ma.enset.logistique.model.*;
import ma.enset.logistique.tarification.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TarificationTest {
    private static final double EPS = 1e-9;
    private final Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);
    private final Site kenitra = new Site("KENITRA", "Kenitra", SiteType.POINT_RELAIS);

    @Test
    void formuleStandard() {
        double cout = new PolitiqueStandard().calculer(10, 90);
        assertEquals(27.20, cout, EPS);
    }

    @Test
    void formuleExpress() {
        double cout = new PolitiqueExpress().calculer(10, 90);
        assertEquals(40.80, cout, EPS);
    }

    @Test
    void remplacementDePolitiqueSurTroncon() {
        Troncon troncon = new Troncon(casa, rabat, 90);
        assertEquals(27.20, troncon.calculerCout(10), EPS);
        troncon.setPolitiqueTarifaire(new PolitiqueExpress());
        assertEquals(40.80, troncon.calculerCout(10), EPS);
        troncon.setPolitiqueTarifaire(new PolitiqueStandard());
        assertEquals(27.20, troncon.calculerCout(10), EPS);
    }

    @Test
    void adaptateurArrondiGrammeEtConversionCentimes() {
        int[] poidsRecu = new int[1];
        AncienCalculateurTarifaire faux = new AncienCalculateurTarifaire() {
            @Override
            public int prixCentimes(int poidsGrammes, double distanceKm) {
                poidsRecu[0] = poidsGrammes;
                return 1234;
            }
        };
        AdaptateurAncienCalculateur adaptateur = new AdaptateurAncienCalculateur(faux);

        double cout = adaptateur.calculer(1.2345, 90);
        assertEquals(1235, poidsRecu[0]);
        assertEquals(12.34, cout, EPS);
    }

    @Test
    void adaptateurAvecAncienCalculateurReconstitue() {
        double cout = new AdaptateurAncienCalculateur().calculer(10, 90);
        assertEquals(19.50, cout, EPS);
    }

    @Test
    void adaptateurUtilisableCommePolitiqueDeTroncon() {
        Troncon troncon = new Troncon(casa, rabat, 90, new AdaptateurAncienCalculateur());
        assertEquals(19.50, troncon.calculerCout(10), EPS);
    }

    @Test
    void exempleDuSujetCoutTotal() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45));
        assertEquals(50.80, expedition.estimerCout(), EPS);
    }
}
