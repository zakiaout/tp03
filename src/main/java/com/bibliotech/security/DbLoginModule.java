package com.bibliotech.security;

import com.bibliotech.persistence.UtilisateurRepository;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;
import java.util.Arrays;

public class DbLoginModule extends UtilisateurLoginModule {
    private static final String HASH_FACTICE = PasswordHasher.hash("verification-compte-inconnu");
    private final UtilisateurRepository utilisateurs;

    public DbLoginModule() {
        this(new UtilisateurRepository());
    }

    DbLoginModule(UtilisateurRepository utilisateurs) {
        this.utilisateurs = utilisateurs;
    }

    @Override
    public boolean login() throws LoginException {
        var login = new NameCallback("Identifiant");
        var password = new PasswordCallback("Mot de passe", false);
        char[] valeur = null;
        try {
            lire(login, password);
            valeur = password.getPassword();
            if (login.getName() == null || valeur == null) {
                throw new FailedLoginException("Authentification refusée.");
            }
            var utilisateur = utilisateurs.findByLogin(login.getName()).orElse(null);
            var hash = utilisateur == null ? HASH_FACTICE : utilisateur.getPasswordHash();
            boolean correct = PasswordHasher.verify(new String(valeur), hash);
            if (!correct || utilisateur == null || !utilisateur.isActif()) {
                throw new FailedLoginException("Authentification refusée.");
            }
            return preparer(utilisateur);
        } finally {
            if (valeur != null) {
                Arrays.fill(valeur, '\0');
            }
            password.clearPassword();
        }
    }
}

