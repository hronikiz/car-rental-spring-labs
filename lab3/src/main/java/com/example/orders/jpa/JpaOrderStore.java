package com.example.orders.jpa;

import jakarta.persistence.*;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
@Profile("jpa")
public class JpaOrderStore implements OrderStore {
    private final EntityManagerFactory emf;

    public JpaOrderStore(EntityManagerFactory f) {
        emf = f;
    }

    public void save(Order o) {
        EntityManager em = emf.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(new OrderEntity(o));
            tx.commit();
        } catch (RuntimeException e) {
            if (tx.isActive())
                tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Order> findById(long id) {
        try (EntityManager em = emf.createEntityManager()) {
            OrderEntity e = em.find(OrderEntity.class, id);
            return Optional.ofNullable(e).map(OrderEntity::toOrder);
        }
    }
}
