package com.bibliotech.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TokenStore {
    public static final Duration DUREE = Duration.ofHours(1);
    private static final TokenStore INSTANCE = new TokenStore(Clock.systemUTC(), DUREE);
    private final ConcurrentHashMap<UUID, Token> tokens = new ConcurrentHashMap<>();
    private final Clock clock;
    private final Duration duree;

    public TokenStore(Clock clock, Duration duree) {
        this.clock = clock;
        this.duree = duree;
    }

    public static TokenStore shared() {
        return INSTANCE;
    }

    public String issue(Long utilisateurId) {
        Instant maintenant = clock.instant();
        tokens.values().removeIf(token -> !token.expireA().isAfter(maintenant));
        UUID id = UUID.randomUUID();
        tokens.put(id, new Token(utilisateurId, maintenant.plus(duree)));
        return id.toString();
    }

    public Optional<Long> verifier(String bearer) {
        if (bearer == null || bearer.length() != 36) {
            return Optional.empty();
        }
        UUID id;
        try {
            id = UUID.fromString(bearer);
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
        var token = tokens.get(id);
        if (token == null) {
            return Optional.empty();
        }
        if (!token.expireA().isAfter(clock.instant())) {
            tokens.remove(id, token);
            return Optional.empty();
        }
        return Optional.of(token.utilisateurId());
    }

    private record Token(Long utilisateurId, Instant expireA) {}
}

