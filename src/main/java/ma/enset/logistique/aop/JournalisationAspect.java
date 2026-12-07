package ma.enset.logistique.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Aspect
public final class JournalisationAspect {
    private static final Logger LOGGER = Logger.getLogger(JournalisationAspect.class.getName());

    private static final List<EntreeJournal> JOURNAL = new ArrayList<>();
    private static JournalisationAspect instance;

    public JournalisationAspect() {
        instance = this;
    }

    public static JournalisationAspect getInstance() {
        if (instance == null) {
            instance = new JournalisationAspect();
        }
        return instance;
    }

    @Around("execution(public * ma.enset.logistique.model..*(..)) "
            + "|| execution(public * ma.enset.logistique.tarification..*(..)) "
            + "|| execution(public * ma.enset.logistique.observation..*(..))")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        String nomMethode = joinPoint.getSignature().getName();
        try {
            Object resultat = joinPoint.proceed();
            journaliser(new EntreeJournal(nomMethode, true, null));
            return resultat;
        } catch (Throwable exception) {
            journaliser(new EntreeJournal(nomMethode, false,
                    exception.getClass().getSimpleName() + " : " + exception.getMessage()));
            throw exception;
        }
    }

    private void journaliser(EntreeJournal entree) {
        JOURNAL.add(entree);
        if (entree.succes()) {
            LOGGER.log(Level.INFO, "{0}", entree);
        } else {
            LOGGER.log(Level.WARNING, "{0}", entree);
        }
    }

    public List<EntreeJournal> getJournal() {
        return Collections.unmodifiableList(new ArrayList<>(JOURNAL));
    }

    public boolean contientAppel(String nomMethode, boolean succes) {
        return JOURNAL.stream().anyMatch(e -> e.nomMethode().equals(nomMethode) && e.succes() == succes);
    }

    public void effacerJournal() {
        JOURNAL.clear();
    }
}
