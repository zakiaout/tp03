package com.bibliotech.service;

import com.bibliotech.model.Livre;
import com.bibliotech.model.Role;
import com.bibliotech.security.Identite;
import com.bibliotech.security.UserPrincipal;
import org.junit.jupiter.api.Test;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AutorisationsTest {
    private final Identite alice = new Identite(new UserPrincipal("alice", 7L, 10L), Set.of(Role.USER));

    @Test
    void ecritureCatalogueDirecteInterditeSansPasserParLaResource() {
        var service = new LivreService();
        var livre = new Livre("Effective Java", "Joshua Bloch", 2018, 1);
        assertThrows(AccesInterditException.class, () -> service.creer(livre, alice));
        assertThrows(AccesInterditException.class, () -> service.modifier(1, livre, alice));
        assertThrows(AccesInterditException.class, () -> service.modifierStock(1, 4, alice));
        assertThrows(AccesInterditException.class, () -> service.supprimer(1, alice));
    }

    @Test
    void empruntPourUnAutreEtudiantInterditAvantTransaction() {
        assertThrows(AccesInterditException.class,
                () -> new EmpruntService().enregistrerEmprunt(1L, 11L, 14, alice));
    }
}

