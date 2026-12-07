package ma.enset.logistique;

import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.SiteType;
import ma.enset.logistique.model.Troncon;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelValidationTest {
    private final Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);

    @Test
    void poidsStrictementPositif() {
        assertThrows(IllegalArgumentException.class, () -> new Colis("C1", 0));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C1", -2.5));
        assertThrows(IllegalArgumentException.class, () -> new Colis("C1", Double.NaN));
        assertEquals(2.5, new Colis("C1", 2.5).getPoidsKg());
    }

    @Test
    void referenceNonVide() {
        assertThrows(IllegalArgumentException.class, () -> new Colis(" ", 1));
        assertThrows(IllegalArgumentException.class, () -> new Colis(null, 1));
    }

    @Test
    void distanceStrictementPositive() {
        assertThrows(IllegalArgumentException.class, () -> new Troncon(casa, rabat, 0));
        assertThrows(IllegalArgumentException.class, () -> new Troncon(casa, rabat, -90));
        assertEquals(90, new Troncon(casa, rabat, 90).getDistanceKm());
    }

    @Test
    void tronconVersMemeSiteRefuse() {
        assertThrows(IllegalArgumentException.class, () -> new Troncon(casa, new Site("CASA", "Autre nom", SiteType.DEPOT), 10));
    }

    @Test
    void siteValideSonCodeEtSonNom() {
        assertThrows(IllegalArgumentException.class, () -> new Site("", "X", SiteType.DEPOT));
        assertThrows(IllegalArgumentException.class, () -> new Site("X", " ", SiteType.DEPOT));
        assertThrows(NullPointerException.class, () -> new Site("X", "X", null));
    }

    @Test
    void identiteSiteParCode() {
        assertEquals(casa, new Site("CASA", "Casablanca", SiteType.DEPOT));
        assertEquals(SiteType.CENTRE_TRI, rabat.getType());
    }
}
