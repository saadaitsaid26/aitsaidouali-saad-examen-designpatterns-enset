package com.project.expedition.aspect;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.DeclarePrecedence;

/**
 * Aspect de journalisation : enveloppe les méthodes du modèle applicatif
 * (hors aspect, security, ui et Demo) et trace leur succès ou exception.
 */
@Aspect
@DeclarePrecedence("com.project.expedition.aspect.JournalisationAspect, com.project.expedition.aspect.SecuriteAspect")
public class JournalisationAspect {

    private static final Logger LOGGER = Logger.getLogger("com.project.expedition.journal");

    @Around("execution(* com.project.expedition.model..*(..)) "
            + "|| execution(* com.project.expedition.tarif..*(..)) "
            + "|| execution(* com.project.expedition.legacy..*(..)) "
            + "|| execution(* com.project.expedition.etat..*(..)) "
            + "|| execution(* com.project.expedition.observer..*(..))")
    public Object journaliser(ProceedingJoinPoint joinPoint) throws Throwable {
        String methode = joinPoint.getSignature().toShortString();
        try {
            Object resultat = joinPoint.proceed();
            LOGGER.log(Level.INFO, "[LOG] {0} -> OK", methode);
            return resultat;
        } catch (Throwable t) {
            LOGGER.log(Level.WARNING, "[LOG] {0} -> EXCEPTION ({1}: {2})",
                    new Object[]{methode, t.getClass().getSimpleName(), t.getMessage()});
            throw t;
        }
    }
}
