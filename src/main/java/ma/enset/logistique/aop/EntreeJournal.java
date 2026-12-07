package ma.enset.logistique.aop;

public record EntreeJournal(String nomMethode, boolean succes, String detail) {
    @Override
    public String toString() {
        return succes ? nomMethode + " : SUCCES" : nomMethode + " : EXCEPTION (" + detail + ")";
    }
}
