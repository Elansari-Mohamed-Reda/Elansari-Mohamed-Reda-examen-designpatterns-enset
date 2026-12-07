package ma.enset.logistique.aop;

import ma.enset.logistique.securite.AccesRefuseException;
import ma.enset.logistique.securite.ContexteSecurite;
import ma.enset.logistique.securite.Utilisateur;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

@Aspect
public final class ControleAccesAspect {
    @Around("execution(public void ma.enset.logistique.model.Expedition.expedier(..)) "
            + "|| execution(public void ma.enset.logistique.model.Expedition.confirmerLivraison(..))")
    public Object verifierAcces(ProceedingJoinPoint joinPoint) throws Throwable {
        Utilisateur utilisateur = ContexteSecurite.getUtilisateur();
        if (utilisateur == null || !utilisateur.estAgent()) {
            throw new AccesRefuseException(
                    "Acces refuse pour " + joinPoint.getSignature().getName()
                            + "() : role AGENT requis, utilisateur connecte = "
                            + (utilisateur == null ? "aucun" : utilisateur.toString()));
        }
        return joinPoint.proceed();
    }
}
