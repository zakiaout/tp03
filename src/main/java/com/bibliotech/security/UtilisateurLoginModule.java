package com.bibliotech.security;

import com.bibliotech.model.Utilisateur;
import javax.security.auth.Subject;
import javax.security.auth.callback.Callback;
import javax.security.auth.callback.CallbackHandler;
import javax.security.auth.callback.UnsupportedCallbackException;
import javax.security.auth.login.LoginException;
import javax.security.auth.spi.LoginModule;
import java.io.IOException;
import java.security.Principal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

abstract class UtilisateurLoginModule implements LoginModule {
    private Subject subject;
    private CallbackHandler handler;
    private final Set<Principal> prepare = new HashSet<>();
    private final Set<Principal> ajoute = new HashSet<>();

    @Override
    public void initialize(Subject subject, CallbackHandler handler,
                           Map<String, ?> sharedState, Map<String, ?> options) {
        this.subject = subject;
        this.handler = handler;
    }

    protected void lire(Callback... callbacks) throws LoginException {
        if (handler == null) {
            throw new LoginException("Callbacks JAAS indisponibles.");
        }
        try {
            handler.handle(callbacks);
        } catch (IOException | UnsupportedCallbackException e) {
            LoginException erreur = new LoginException("Échec des callbacks JAAS.");
            erreur.initCause(e);
            throw erreur;
        }
    }

    protected boolean preparer(Utilisateur utilisateur) {
        var etudiant = utilisateur.getEtudiant();
        prepare.add(new UserPrincipal(utilisateur.getLogin(), utilisateur.getId(),
                etudiant == null ? null : etudiant.getId()));
        utilisateur.getRoles().forEach(role -> prepare.add(new RolePrincipal(role)));
        return true;
    }

    @Override
    public boolean commit() {
        if (prepare.isEmpty()) {
            return false;
        }
        for (Principal principal : prepare) {
            if (subject.getPrincipals().add(principal)) {
                ajoute.add(principal);
            }
        }
        prepare.clear();
        return true;
    }

    @Override
    public boolean abort() {
        return logout();
    }

    @Override
    public boolean logout() {
        boolean authentifie = !prepare.isEmpty() || !ajoute.isEmpty();
        subject.getPrincipals().removeAll(ajoute);
        ajoute.clear();
        prepare.clear();
        return authentifie;
    }
}

