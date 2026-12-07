package ma.enset.logistique;

import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.SiteType;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.model.options.ManutentionSpeciale;
import ma.enset.logistique.model.options.SuiviRenforce;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OptionsTest {
    private static final double EPS = 1e-9;
    private final Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);

    private Troncon tronconStandard10kg() {
        return new Troncon(casa, rabat, 90);
    }

    @Test
    void sansOption() {
        assertEquals(27.20, tronconStandard10kg().calculerCout(10), EPS);
    }

    @Test
    void suiviRenforceAjoute3Dh() {
        Troncon troncon = tronconStandard10kg();
        troncon.ajouterSuiviRenforce();
        assertEquals(30.20, troncon.calculerCout(10), EPS);
    }

    @Test
    void manutentionSpecialeAjoute7Dh() {
        Troncon troncon = tronconStandard10kg();
        troncon.ajouterManutentionSpeciale();
        assertEquals(34.20, troncon.calculerCout(10), EPS);
    }

    @Test
    void optionsCumulees() {
        Troncon troncon = tronconStandard10kg();
        troncon.ajouterSuiviRenforce();
        troncon.ajouterManutentionSpeciale();
        assertEquals(37.20, troncon.calculerCout(10), EPS);
    }

    @Test
    void decorateursUtilisablesDirectement() {
        Troncon troncon = tronconStandard10kg();
        double cout = new ManutentionSpeciale(new SuiviRenforce(troncon)).calculerCout(10);
        assertEquals(37.20, cout, EPS);
    }
}
