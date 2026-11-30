package com.bibliotech.integration;

import com.bibliotech.model.Livre;
import com.bibliotech.persistence.JpaUtil;
import com.bibliotech.persistence.LivreRepository;
import jakarta.persistence.RollbackException;
import jakarta.persistence.OptimisticLockException;
import java.util.Map;
import java.util.stream.IntStream;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class RepositoryIT {
    @BeforeAll
    static void preparer() {
        JpaUtil.initialiser("bibliotechTestPU", Map.of());
    }

    @AfterAll
    static void fermer() {
        JpaUtil.close();
    }

    @Test
    void paginationDixDixCinqSansDoublon() {
        var repo = new LivreRepository();
        IntStream.range(0, 25).forEach(i -> repo.save(new Livre("Titre-%02d".formatted(i),
                "Auteur test pagination", 2020, 1)));
        var p0 = repo.findAll(0, 10);
        var p1 = repo.findAll(1, 10);
        var p2 = repo.findAll(2, 10);
        assertEquals(10, p0.size());
        assertEquals(10, p1.size());
        assertEquals(5, p2.size());
        assertEquals("Titre-10", p1.getFirst().getTitre());
        assertEquals("Titre-24", p2.getLast().getTitre());
        assertEquals(10, repo.rechercher("AUTEUR TEST PAGINATION", 1, 10).size());
    }

    @Test
    void versionEmpecheUneMiseAJourPerdue() {
        var repo = new LivreRepository();
        var id = repo.save(new Livre("Test version", "Auteur", 2020, 2)).getId();
        try (var em1 = JpaUtil.newEntityManager(); var em2 = JpaUtil.newEntityManager()) {
            var t1 = em1.getTransaction();
            var t2 = em2.getTransaction();
            t1.begin();
            t2.begin();
            try {
                var a = em1.find(Livre.class, id);
                var b = em2.find(Livre.class, id);
                a.setExemplairesDisponibles(1);
                b.setExemplairesDisponibles(0);
                t1.commit();
                var conflit = assertThrows(RollbackException.class, t2::commit);
                assertInstanceOf(OptimisticLockException.class, conflit.getCause());
            } finally {
                if (t1.isActive()) { t1.rollback(); }
                if (t2.isActive()) { t2.rollback(); }
            }
        }
        assertEquals(1, repo.findById(id).orElseThrow().getExemplairesDisponibles());
        repo.deleteById(id);
    }
}

