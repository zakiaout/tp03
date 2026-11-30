package com.bibliotech.security;

import javax.security.auth.callback.*;
import javax.security.auth.login.Configuration;
import javax.security.auth.login.LoginContext;
import javax.security.auth.login.LoginException;
import java.security.URIParameter;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.Objects;
import org.slf4j.LoggerFactory;

public final class Jaas {
    private static final String LOGIN = "BiblioTechLogin";
    private static final String TOKEN = "BiblioTechToken";

    private final Configuration configuration;

    public Jaas() {
        var source = Objects.requireNonNull(Jaas.class.getResource("/jaas.conf"), "jaas.conf manquant");
        try {
            configuration = Configuration.getInstance("JavaLoginConfig", new URIParameter(source.toURI()));
        } catch (NoSuchAlgorithmException | URISyntaxException e) {
            throw new IllegalStateException("Configuration JAAS illisible.", e);
        }
        if (configuration.getAppConfigurationEntry(LOGIN) == null
                || configuration.getAppConfigurationEntry(TOKEN) == null) {
            throw new IllegalStateException("Les deux entrées JAAS BiblioTech sont requises.");
        }
        LoggerFactory.getLogger(Jaas.class).atInfo().addKeyValue("event", "jaas.configuration.loaded")
                .log("Modules BiblioTechLogin et BiblioTechToken chargés.");
    }

    public Identite avecMotDePasse(String login, String password) throws LoginException {
        char[] secret = password.toCharArray();
        try {
            return authentifier(LOGIN, callbacks -> {
                for (Callback callback : callbacks) {
                    if (callback instanceof NameCallback nom) {
                        nom.setName(login);
                    } else if (callback instanceof PasswordCallback motDePasse) {
                        motDePasse.setPassword(secret);
                    } else {
                        throw new UnsupportedCallbackException(callback);
                    }
                }
            });
        } finally {
            Arrays.fill(secret, '\0');
        }
    }

    public Identite avecToken(String valeur) throws LoginException {
        return authentifier(TOKEN, callbacks -> {
            for (Callback callback : callbacks) {
                if (callback instanceof TokenCallback token) {
                    token.setToken(valeur);
                } else {
                    throw new UnsupportedCallbackException(callback);
                }
            }
        });
    }

    private Identite authentifier(String nom, CallbackHandler handler) throws LoginException {
        var contexte = new LoginContext(nom, null, handler, configuration);
        contexte.login();
        try {
            return Identite.from(contexte.getSubject());
        } finally {
            contexte.logout();
        }
    }
}

