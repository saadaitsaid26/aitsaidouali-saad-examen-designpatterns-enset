package com.project.expedition.security;

/**
 * Contexte de sécurité conservant le rôle courant (CLIENT par défaut).
 */
public final class ContexteSecurite {

    private static final ThreadLocal<Role> ROLE_COURANT = ThreadLocal.withInitial(() -> Role.CLIENT);

    private ContexteSecurite() {
    }

    public static Role getRole() {
        return ROLE_COURANT.get();
    }

    public static void setRole(Role role) {
        if (role == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire");
        }
        ROLE_COURANT.set(role);
    }

    public static void reset() {
        ROLE_COURANT.set(Role.CLIENT);
    }
}
