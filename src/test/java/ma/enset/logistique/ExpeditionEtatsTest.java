package ma.enset.logistique;

import ma.enset.logistique.model.*;
import ma.enset.logistique.observation.TableauDeBord;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ExpeditionEtatsTest {
    private static final double EPS = 1e-9;
    private final Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);
    private final Site kenitra = new Site("KENITRA", "Kenitra", SiteType.POINT_RELAIS);

    @BeforeEach
    void connecterAgent() {
        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
    }

    @AfterEach
    void deconnecter() {
        ContexteSecurite.effacer();
    }

    private Expedition expeditionValide() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90));
        expedition.ajouterTroncon(new Troncon(rabat, kenitra, 45));
        return expedition;
    }

    @Test
    void etatInitialPreparation() {
        assertEquals("Preparation", expeditionValide().getNomEtat());
    }

    @Test
    void itineraireVideInvalideEtEstimationRefusee() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        assertFalse(expedition.estItineraireValide());
        assertThrows(IllegalStateException.class, expedition::estimerCout);
    }

    @Test
    void discontinuiteInvalide() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90));
        expedition.ajouterTroncon(new Troncon(kenitra, casa, 45));
        assertFalse(expedition.estItineraireValide());
        assertThrows(IllegalStateException.class, expedition::estimerCout);
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("Preparation", expedition.getNomEtat());
    }

    @Test
    void continuiteParCodeDeSite() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90));

        expedition.ajouterTroncon(new Troncon(new Site("RABAT", "Rabat", SiteType.CENTRE_TRI), kenitra, 45));
        assertTrue(expedition.estItineraireValide());
    }

    @Test
    void transitionsAutorisees() {
        Expedition expedition = expeditionValide();
        expedition.expedier();
        assertEquals("En transit", expedition.getNomEtat());
        expedition.confirmerLivraison();
        assertEquals("Livree", expedition.getNomEtat());
    }

    @Test
    void transitionsRefuseesEtatInchange() {
        Expedition expedition = expeditionValide();
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Preparation", expedition.getNomEtat());

        expedition.expedier();
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("En transit", expedition.getNomEtat());

        expedition.confirmerLivraison();
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals("Livree", expedition.getNomEtat());
    }

    @Test
    void modificationItineraireUniquementEnPreparation() {
        Expedition expedition = expeditionValide();
        expedition.ajouterTroncon(new Troncon(kenitra, casa, 130));
        assertEquals(3, expedition.getTroncons().size());

        expedition.expedier();
        Troncon autre = new Troncon(kenitra, casa, 130);
        assertThrows(IllegalStateException.class, () -> expedition.ajouterTroncon(autre));
        assertThrows(IllegalStateException.class, () -> expedition.retirerTroncon(autre));
        assertThrows(IllegalStateException.class, expedition::viderItineraire);
        assertEquals(3, expedition.getTroncons().size());
    }

    @Test
    void expedierSansItineraireRefuse() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        assertThrows(IllegalStateException.class, expedition::expedier);
        assertEquals("Preparation", expedition.getNomEtat());
    }

    @Test
    void notificationAbonnementEtDesabonnement() {
        Expedition expedition = expeditionValide();
        TableauDeBord tableauDeBord = new TableauDeBord();
        expedition.ajouterObservateur(tableauDeBord);

        expedition.expedier();
        assertEquals(1, tableauDeBord.getNombreEvenements());
        assertEquals("COL-1 : Preparation -> En transit", tableauDeBord.getDernierEvenement());

        expedition.retirerObservateur(tableauDeBord);
        expedition.confirmerLivraison();
        assertEquals(1, tableauDeBord.getNombreEvenements());
    }

    @Test
    void refusNeDeclencheAucuneNotification() {
        Expedition expedition = expeditionValide();
        TableauDeBord tableauDeBord = new TableauDeBord();
        expedition.ajouterObservateur(tableauDeBord);

        assertThrows(IllegalStateException.class, expedition::confirmerLivraison);
        assertEquals(0, tableauDeBord.getNombreEvenements());
    }

    @Test
    void abonnementSansDoublon() {
        Expedition expedition = expeditionValide();
        TableauDeBord tableauDeBord = new TableauDeBord();
        expedition.ajouterObservateur(tableauDeBord);
        expedition.ajouterObservateur(tableauDeBord);
        expedition.expedier();
        assertEquals(1, tableauDeBord.getNombreEvenements());
    }

    @Test
    void coutTotalAvecOptions() {
        Expedition expedition = expeditionValide();
        expedition.getTroncons().get(0).ajouterSuiviRenforce();

        assertEquals(53.80, expedition.estimerCout(), EPS);
    }
}
