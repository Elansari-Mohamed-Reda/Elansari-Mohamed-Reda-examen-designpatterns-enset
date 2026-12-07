package ma.enset.logistique;

import ma.enset.logistique.aop.JournalisationAspect;
import ma.enset.logistique.model.*;
import ma.enset.logistique.observation.TableauDeBord;
import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Utilisateur;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AopTest {
    private final Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
    private final Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);

    private Expedition expeditionValide() {
        Expedition expedition = new Expedition(new Colis("COL-1", 10));
        expedition.ajouterTroncon(new Troncon(casa, rabat, 90));
        return expedition;
    }

    @BeforeEach
    void preparer() {
        ContexteSecurite.effacer();
        JournalisationAspect.getInstance().effacerJournal();
    }

    @AfterEach
    void nettoyer() {
        ContexteSecurite.effacer();
    }

    @Test
    void accesAgentAutorise() {
        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
        Expedition expedition = expeditionValide();
        expedition.expedier();
        assertEquals("En transit", expedition.getNomEtat());
        expedition.confirmerLivraison();
        assertEquals("Livree", expedition.getNomEtat());
    }

    @Test
    void accesClientRefuseEtatInchange() {
        ContexteSecurite.definirUtilisateur(Utilisateur.client("client1"));
        Expedition expedition = expeditionValide();
        TableauDeBord tableauDeBord = new TableauDeBord();
        expedition.ajouterObservateur(tableauDeBord);

        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertEquals("Preparation", expedition.getNomEtat());
        assertEquals(0, tableauDeBord.getNombreEvenements());
    }

    @Test
    void accesSansUtilisateurRefuse() {
        Expedition expedition = expeditionValide();
        assertThrows(AccesRefuseException.class, expedition::expedier);
        assertEquals("Preparation", expedition.getNomEtat());
    }

    @Test
    void confirmationRefuseePourNonAgent() {
        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
        Expedition expedition = expeditionValide();
        expedition.expedier();

        ContexteSecurite.definirUtilisateur(Utilisateur.client("client1"));
        assertThrows(AccesRefuseException.class, expedition::confirmerLivraison);
        assertEquals("En transit", expedition.getNomEtat());
    }

    @Test
    void journalisationSuccesEtException() {
        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
        Expedition expedition = expeditionValide();
        JournalisationAspect.getInstance().effacerJournal();

        expedition.expedier();
        assertThrows(IllegalStateException.class, expedition::expedier);

        JournalisationAspect aspect = JournalisationAspect.getInstance();
        assertTrue(aspect.contientAppel("expedier", true), "succes de expedier attendu dans le journal");
        assertTrue(aspect.contientAppel("expedier", false), "exception de expedier attendue dans le journal");
    }

    @Test
    void journalisationDesMethodesDuModele() {
        Expedition expedition = expeditionValide();
        JournalisationAspect.getInstance().effacerJournal();
        expedition.estimerCout();
        assertTrue(JournalisationAspect.getInstance().contientAppel("estimerCout", true));
    }

    @Test
    void exceptionMetierResteObservable() {
        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
        Expedition expedition = expeditionValide();
        expedition.expedier();

        IllegalStateException exception = assertThrows(IllegalStateException.class, expedition::expedier);
        assertTrue(exception.getMessage().contains("transit"));
    }

    @Test
    void lesAspectsSontBienDesAspectsAspectJ() {
        assertTrue(JournalisationAspect.class.isAnnotationPresent(Aspect.class));
        assertTrue(ma.enset.logistique.aop.ControleAccesAspect.class.isAnnotationPresent(Aspect.class));
    }
}
