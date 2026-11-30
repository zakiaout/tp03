package com.bibliotech.persistence;

import jakarta.persistence.EntityManager;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Logger;

public final class Tx {
    private static final Logger LOG = Logger.getLogger(Tx.class.getName());
    private final Supplier<EntityManager> ouvrir;

    public Tx(Supplier<EntityManager> ouvrir) {
        this.ouvrir = ouvrir;
    }

    public static <T> T inTransaction(Function<EntityManager, T> travail) {
        return executer(JpaUtil::newEntityManager, travail);
    }

    public <T> T executer(Function<EntityManager, T> travail) {
        return executer(ouvrir, travail);
    }

    private static <T> T executer(Supplier<EntityManager> ouvrir, Function<EntityManager, T> travail) {
        try (var em = ouvrir.get()) {
            var transaction = em.getTransaction();
            transaction.begin();
            LOG.fine("BEGIN");
            try {
                T resultat = travail.apply(em);
                transaction.commit();
                LOG.fine("COMMIT");
                return resultat;
            } catch (RuntimeException | Error e) {
                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                        LOG.fine("ROLLBACK");
                    } catch (RuntimeException rollback) {
                        e.addSuppressed(rollback);
                    }
                }
                throw e;
            }
        }
    }
}

