package ma.enset.logistique.securite;

import java.util.Objects;

public final class Utilisateur {
    private final String nom;
    private final Role role;

    public Utilisateur(String nom, Role role) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'utilisateur ne doit pas etre vide");
        }
        this.nom = nom.trim();
        this.role = Objects.requireNonNull(role, "Le role est obligatoire");
    }

    public static Utilisateur agent(String nom) {
        return new Utilisateur(nom, Role.AGENT);
    }

    public static Utilisateur client(String nom) {
        return new Utilisateur(nom, Role.CLIENT);
    }

    public String getNom() {
        return nom;
    }

    public Role getRole() {
        return role;
    }

    public boolean estAgent() {
        return role == Role.AGENT;
    }

    @Override
    public String toString() {
        return nom + " (" + role + ")";
    }
}
