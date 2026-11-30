package com.bibliotech.security;

import org.mindrot.jbcrypt.BCrypt;
import java.nio.charset.StandardCharsets;

public final class PasswordHasher {
    private static final int COUT = 12;

    private PasswordHasher() {}

    public static String hash(String motDePasse) {
        if (!compatible(motDePasse)) {
            throw new IllegalArgumentException("Le mot de passe doit contenir entre 1 et 72 octets UTF-8.");
        }
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(COUT));
    }

    public static boolean verify(String motDePasse, String hash) {
        if (!compatible(motDePasse)) {
            return false;
        }
        return BCrypt.checkpw(motDePasse, hash);
    }

    private static boolean compatible(String motDePasse) {
        return motDePasse != null && !motDePasse.isEmpty()
                && motDePasse.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
}

