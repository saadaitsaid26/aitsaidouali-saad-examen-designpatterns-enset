package com.project.expedition.aspect;

import com.project.expedition.security.ContexteSecurite;
import com.project.expedition.security.Role;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;

/**
 * Aspect de contrôle d'accès : seul le rôle AGENT peut expédier ou confirmer la livraison.
 */
@Aspect
public class SecuriteAspect {

    @Around("execution(* com.project.expedition.model.Expedition.expedier(..)) "
            + "|| execution(* com.project.expedition.model.Expedition.confirmerLivraison(..))")
    public Object verifierAcces(ProceedingJoinPoint joinPoint) throws Throwable {
        if (ContexteSecurite.getRole() != Role.AGENT) {
            throw new SecurityException(
                    "Accès refusé pour le rôle " + ContexteSecurite.getRole()
                            + " sur " + joinPoint.getSignature().getName() + "()");
        }
        return joinPoint.proceed();
    }
}
