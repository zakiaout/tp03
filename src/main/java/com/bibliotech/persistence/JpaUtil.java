package com.bibliotech.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.Map;

public final class JpaUtil {
    private static EntityManagerFactory emf;

    private JpaUtil() {}

    public static synchronized void initialiser() {
        if (emf == null) {
            initialiser("bibliotechPU", Map.of(
                    "jakarta.persistence.jdbc.url", lireVariable("DB_URL"),
                    "jakarta.persistence.jdbc.user", lireVariable("DB_USER"),
                    "jakarta.persistence.jdbc.password", lireVariable("DB_PASSWORD")));
        }
    }

    public static synchronized void initialiser(String unite, Map<String, ?> options) {
        if (emf != null) {
            throw new IllegalStateException("Fabrique JPA déjà initialisée.");
        }
        emf = Persistence.createEntityManagerFactory(unite, options);
    }

    public static synchronized EntityManager newEntityManager() {
        initialiser();
        return emf.createEntityManager();
    }

    public static synchronized void close() {
        if (emf != null) {
            try {
                emf.close();
            } finally {
                emf = null;
            }
        }
    }

    private static String lireVariable(String nom) {
        String valeur = System.getenv(nom);
        if (valeur == null || valeur.isBlank()) {
            throw new IllegalStateException("Variable d’environnement manquante : " + nom);
        }
        return valeur;
    }
}

