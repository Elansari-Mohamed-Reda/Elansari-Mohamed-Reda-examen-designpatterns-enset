package ma.enset.logistique.securite;

public final class ContexteSecurite {
    private static final ThreadLocal<Utilisateur> UTILISATEUR = new ThreadLocal<>();

    private ContexteSecurite() {
    }

    public static void definirUtilisateur(Utilisateur utilisateur) {
        if (utilisateur == null) {
            UTILISATEUR.remove();
        } else {
            UTILISATEUR.set(utilisateur);
        }
    }

    public static Utilisateur getUtilisateur() {
        return UTILISATEUR.get();
    }

    public static boolean estAgentConnecte() {
        Utilisateur utilisateur = UTILISATEUR.get();
        return utilisateur != null && utilisateur.estAgent();
    }

    public static void effacer() {
        UTILISATEUR.remove();
    }
}
