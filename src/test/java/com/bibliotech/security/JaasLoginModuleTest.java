package com.bibliotech.security;

import com.bibliotech.model.Etudiant;
import com.bibliotech.model.Role;
import com.bibliotech.model.Utilisateur;
import com.bibliotech.persistence.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import javax.security.auth.Subject;
import javax.security.auth.callback.NameCallback;
import javax.security.auth.callback.PasswordCallback;
import javax.security.auth.login.FailedLoginException;
import java.time.*;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JaasLoginModuleTest {
    @Test
    void leFichierDeConfigurationChargeLesDeuxModules() {
        assertDoesNotThrow(Jaas::new);
    }

    @Test
    void motDePasseCorrectEtNettoyageDesPrincipals() throws Exception {
        var repo = mock(UtilisateurRepository.class);
        var user = utilisateur();
        when(repo.findByLogin("alice")).thenReturn(Optional.of(user));
        var subject = new Subject();
        var module = new DbLoginModule(repo);
        module.initialize(subject, callbacks -> {
            ((NameCallback) callbacks[0]).setName("alice");
            ((PasswordCallback) callbacks[1]).setPassword("local-secret".toCharArray());
        }, Map.of(), Map.of());
        assertTrue(module.login());
        assertTrue(module.commit());
        var identite = Identite.from(subject);
        assertEquals(10L, identite.etudiantId());
        assertEquals(Set.of(Role.USER), identite.roles());
        assertTrue(module.logout());
        assertTrue(subject.getPrincipals().isEmpty());
    }

    @Test
    void motDePasseFauxRefuse() {
        var repo = mock(UtilisateurRepository.class);
        var user = utilisateur();
        when(repo.findByLogin("alice")).thenReturn(Optional.of(user));
        var module = new DbLoginModule(repo);
        module.initialize(new Subject(), callbacks -> {
            ((NameCallback) callbacks[0]).setName("alice");
            ((PasswordCallback) callbacks[1]).setPassword("incorrect".toCharArray());
        }, Map.of(), Map.of());
        assertThrows(FailedLoginException.class, module::login);
    }

    @Test
    void tokenValideRechargeUtilisateurEtRoles() throws Exception {
        var tokens = new TokenStore(Clock.systemUTC(), Duration.ofMinutes(5));
        var repo = mock(UtilisateurRepository.class);
        var user = utilisateur();
        when(repo.findById(7L)).thenReturn(Optional.of(user));
        var subject = new Subject();
        var module = testerToken(repo, tokens, tokens.issue(7L), subject);
        assertTrue(module.login());
        assertTrue(module.commit());
        assertEquals(7L, Identite.from(subject).principal().utilisateurId());
        assertFalse(Identite.from(subject).admin());
    }

    @Test
    void jetonInvalideOuExpireAvantLaLectureDuCompte() {
        var repo = mock(UtilisateurRepository.class);
        var tokens = new TokenStore(Clock.systemUTC(), Duration.ZERO);
        assertThrows(FailedLoginException.class,
                testerToken(repo, tokens, tokens.issue(7L), new Subject())::login);
        assertThrows(FailedLoginException.class,
                testerToken(repo, tokens, "invalide", new Subject())::login);
        verifyNoInteractions(repo);
    }

    @Test
    void jetonDuCompteDesactiveEstRefuse() {
        var tokens = new TokenStore(Clock.systemUTC(), Duration.ofMinutes(5));
        var repo = mock(UtilisateurRepository.class);
        var user = utilisateur();
        user.setActif(false);
        when(repo.findById(7L)).thenReturn(Optional.of(user));
        assertThrows(FailedLoginException.class,
                testerToken(repo, tokens, tokens.issue(7L), new Subject())::login);
    }

    private static TokenLoginModule testerToken(UtilisateurRepository repo, TokenStore tokens,
                                                  String valeur, Subject subject) {
        var module = new TokenLoginModule(repo, tokens);
        module.initialize(subject, callbacks -> ((TokenCallback) callbacks[0]).setToken(valeur),
                Map.of(), Map.of());
        return module;
    }

    private static Utilisateur utilisateur() {
        var etudiant = new Etudiant("ET123456", "Dupont", "Alice", "alice@example.test");
        etudiant.setId(10L);
        var user = spy(new Utilisateur("alice", PasswordHasher.hash("local-secret"), etudiant, Set.of(Role.USER)));
        when(user.getId()).thenReturn(7L);
        return user;
    }
}

