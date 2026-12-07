package ma.enset.logistique.demo;

import ma.enset.logistique.model.Colis;
import ma.enset.logistique.model.Expedition;
import ma.enset.logistique.model.Site;
import ma.enset.logistique.model.SiteType;
import ma.enset.logistique.model.Troncon;
import ma.enset.logistique.observation.ServiceInformationClient;
import ma.enset.logistique.observation.TableauDeBord;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Utilisateur;
import ma.enset.logistique.tarification.AdaptateurAncienCalculateur;
import ma.enset.logistique.tarification.PolitiqueExpress;

public final class ApplicationConsole {
    private ApplicationConsole() {
    }

    public static void main(String[] args) {
        Site casa = new Site("CASA", "Casablanca", SiteType.DEPOT);
        Site rabat = new Site("RABAT", "Rabat", SiteType.CENTRE_TRI);
        Site kenitra = new Site("KENITRA", "Kenitra", SiteType.POINT_RELAIS);

        Expedition expedition = new Expedition(new Colis("COL-2026-001", 10));

        Troncon troncon1 = new Troncon(casa, rabat, 90);
        troncon1.ajouterSuiviRenforce();
        Troncon troncon2 = new Troncon(rabat, kenitra, 45);
        troncon2.setPolitiqueTarifaire(new PolitiqueExpress());
        troncon2.ajouterManutentionSpeciale();

        expedition.ajouterTroncon(troncon1);
        expedition.ajouterTroncon(troncon2);

        TableauDeBord tableauDeBord = new TableauDeBord();
        ServiceInformationClient serviceClient = new ServiceInformationClient();
        expedition.ajouterObservateur(tableauDeBord);
        expedition.ajouterObservateur(serviceClient);

        System.out.printf("Itineraire valide : %s%n", expedition.estItineraireValide());
        System.out.printf("Cout estime : %.2f DH%n", expedition.estimerCout());
        System.out.printf("Ancien calculateur adapte (10 kg, 90 km) : %.2f DH%n",
                new AdaptateurAncienCalculateur().calculer(10, 90));

        ContexteSecurite.definirUtilisateur(Utilisateur.client("client1"));
        try {
            expedition.expedier();
        } catch (RuntimeException exception) {
            System.out.println("Expedition refusee (non AGENT) : " + exception.getMessage());
        }

        ContexteSecurite.definirUtilisateur(Utilisateur.agent("agent1"));
        expedition.expedier();
        System.out.println("Apres expedier() : " + expedition.getNomEtat());
        expedition.confirmerLivraison();
        System.out.println("Apres confirmerLivraison() : " + expedition.getNomEtat());

        System.out.println("Evenements tableau de bord : " + tableauDeBord.getEvenements());
        System.out.println("Dernier message client : " + serviceClient.getDernierMessage());

        ContexteSecurite.effacer();
    }
}
