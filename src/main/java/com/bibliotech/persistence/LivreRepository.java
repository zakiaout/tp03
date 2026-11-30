package com.bibliotech.persistence;

import com.bibliotech.model.Livre;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class LivreRepository implements JpaRepository<Livre, Long> {
    private final Supplier<EntityManager> ouvrir;
    private final Tx tx;

    public LivreRepository() {
        this(JpaUtil::newEntityManager);
    }

    public LivreRepository(Supplier<EntityManager> ouvrir) {
        this.ouvrir = ouvrir;
        this.tx = new Tx(ouvrir);
    }

    @Override
    public List<Livre> findAll() {
        return rechercher("", 0, Integer.MAX_VALUE);
    }

    public List<Livre> findAll(int page, int size) {
        return rechercher("", page, size);
    }

    public List<Livre> rechercher(String motCle, int page, int size) {
        try (var em = ouvrir.get()) {
            return em.createQuery("""
                    SELECT l FROM Livre l
                    WHERE LOWER(l.titre) LIKE LOWER(CONCAT('%', :q, '%'))
                       OR LOWER(l.auteur) LIKE LOWER(CONCAT('%', :q, '%'))
                    ORDER BY l.titre, l.id
                    """, Livre.class)
                    .setParameter("q", motCle)
                    .setFirstResult(Math.multiplyExact(page, size))
                    .setMaxResults(size)
                    .getResultList();
        }
    }

    @Override
    public Optional<Livre> findById(Long id) {
        try (var em = ouvrir.get()) {
            return Optional.ofNullable(em.find(Livre.class, id));
        }
    }

    @Override
    public Livre save(Livre livre) {
        return tx.executer(em -> {
            if (livre.getId() == null) {
                em.persist(livre);
                return livre;
            }
            return em.merge(livre);
        });
    }

    @Override
    public void deleteById(Long id) {
        tx.executer(em -> {
            var livre = em.find(Livre.class, id);
            if (livre != null) {
                em.remove(livre);
            }
            return null;
        });
    }
}

