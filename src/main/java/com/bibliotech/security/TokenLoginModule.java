package com.bibliotech.security;

import com.bibliotech.model.Utilisateur;
import com.bibliotech.persistence.UtilisateurRepository;
import javax.security.auth.login.FailedLoginException;
import javax.security.auth.login.LoginException;

public class TokenLoginModule extends UtilisateurLoginModule {
    private final UtilisateurRepository utilisateurs;
    private final TokenStore tokens;

    public TokenLoginModule() {
        this(new UtilisateurRepository(), TokenStore.shared());
    }

    TokenLoginModule(UtilisateurRepository utilisateurs, TokenStore tokens) {
        this.utilisateurs = utilisateurs;
        this.tokens = tokens;
    }

    @Override
    public boolean login() throws LoginException {
        var callback = new TokenCallback();
        lire(callback);
        var utilisateur = tokens.verifier(callback.getToken()).flatMap(utilisateurs::findById)
                .filter(Utilisateur::isActif)
                .orElseThrow(() -> new FailedLoginException("Authentification refusée."));
        return preparer(utilisateur);
    }
}

