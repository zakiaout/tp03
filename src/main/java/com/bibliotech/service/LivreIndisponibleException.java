package com.bibliotech.service;

public class LivreIndisponibleException extends RuntimeException {
    public LivreIndisponibleException(Long livreId) {
        super("Aucun exemplaire disponible pour le livre " + livreId + ".");
    }
}

