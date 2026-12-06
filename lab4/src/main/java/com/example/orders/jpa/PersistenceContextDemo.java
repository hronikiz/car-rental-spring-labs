package com.example.orders.jpa;

import jakarta.persistence.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@Profile("jpa")
public class PersistenceContextDemo implements CommandLineRunner {
    private final EntityManagerFactory emf;

    public PersistenceContextDemo(EntityManagerFactory f) {
        emf = f;
    }

    public void run(String... args) {
        identityAndClear();
        dirtyChecking();
        detachDemo();
        mergeDemo();
        flushRollback();
        batchDemo();
    }

    private void identityAndClear() {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            OrderEntity a = em.find(OrderEntity.class, 201L);
            OrderEntity b = em.find(OrderEntity.class, 201L);
            System.out.println("same instance=" + (a == b) + ", managed=" + em.contains(a));
            em.clear();
            OrderEntity c = em.find(OrderEntity.class, 201L);
            System.out.println("after clear same=" + (a == c) + ", managed=" + em.contains(c));
            em.getTransaction().rollback();
        }
    }

    private void dirtyChecking() {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            OrderEntity o = em.find(OrderEntity.class, 201L);
            System.out.println("before commit managed=" + em.contains(o));
            o.setTotal(new BigDecimal("211.00"));
            em.getTransaction().commit();
        }
    }

    private void detachDemo() {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            OrderEntity o = em.find(OrderEntity.class, 201L);
            em.detach(o);
            o.setTotal(new BigDecimal("212.00"));
            em.getTransaction().commit();
            System.out.println("detached change not synchronized");
        }
    }

    private void mergeDemo() {
        OrderEntity detached;
        try (EntityManager em = emf.createEntityManager()) {
            detached = em.find(OrderEntity.class, 201L);
        }
        detached.setTotal(new BigDecimal("213.00"));
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            OrderEntity managed = em.merge(detached);
            System.out.println(
                    "merge returned managed=" + em.contains(managed) + ", original managed=" + em.contains(detached));
            em.getTransaction().commit();
        }
    }

    private void flushRollback() {
        try (EntityManager em = emf.createEntityManager()) {
            em.getTransaction().begin();
            OrderEntity o = em.find(OrderEntity.class, 201L);
            o.setTotal(new BigDecimal("999.00"));
            em.flush();
            em.getTransaction().rollback();
            System.out.println("flushed update rolled back");
        }
    }

    private void batchDemo() {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            tx.begin();
            em.createQuery("delete from OrderEntity o where o.id between 210 and 214").executeUpdate();
            for (long i = 210; i < 215; i++) {
                em.persist(new OrderEntity(new Order(i, "batch@example.com", "+37360000000", BigDecimal.valueOf(i))));
                if ((i - 209) % 2 == 0) {
                    em.flush();
                    em.clear();
                }
            }
            tx.commit();
        }
    }
}
