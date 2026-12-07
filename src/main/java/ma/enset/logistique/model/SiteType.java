package ma.enset.logistique.model;

public enum SiteType {
    DEPOT("Depot"),
    CENTRE_TRI("Centre de tri"),
    POINT_RELAIS("Point relais");

    private final String libelle;

    SiteType(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
