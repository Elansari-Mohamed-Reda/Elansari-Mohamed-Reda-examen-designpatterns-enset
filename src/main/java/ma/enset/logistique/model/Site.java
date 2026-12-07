package ma.enset.logistique.model;

import java.util.Objects;

public final class Site {
    private final String code;
    private final String nom;
    private final SiteType type;

    public Site(String code, String nom, SiteType type) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Le code du site ne doit pas etre vide");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du site ne doit pas etre vide");
        }
        this.code = code.trim();
        this.nom = nom.trim();
        this.type = Objects.requireNonNull(type, "Le type du site est obligatoire");
    }

    public String getCode() {
        return code;
    }

    public String getNom() {
        return nom;
    }

    public SiteType getType() {
        return type;
    }

    @Override
    public boolean equals(Object autre) {
        if (this == autre) {
            return true;
        }
        if (!(autre instanceof Site site)) {
            return false;
        }
        return code.equals(site.code);
    }

    @Override
    public int hashCode() {
        return code.hashCode();
    }

    @Override
    public String toString() {
        return code + " (" + nom + ", " + type.getLibelle() + ")";
    }
}
