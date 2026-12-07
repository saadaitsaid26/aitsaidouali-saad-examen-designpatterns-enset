package com.project.expedition.model;

import java.util.Objects;

/**
 * Site logistique (dépôt, centre de tri ou point relais).
 */
public class Site {

    private final String nom;
    private final String type;

    public Site(String nom, String type) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du site est obligatoire");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Le type du site est obligatoire");
        }
        this.nom = nom.trim();
        this.type = type.trim();
    }

    public String getNom() {
        return nom;
    }

    public String getType() {
        return type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Site site)) {
            return false;
        }
        return Objects.equals(nom, site.nom) && Objects.equals(type, site.type);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, type);
    }

    @Override
    public String toString() {
        return nom + " (" + type + ")";
    }
}
